"""Check release metadata before expensive native builds (Python standard library)."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]


def verify_translations():
    main = ROOT / 'composeApp/src/desktopMain'
    res = main / 'resources'
    def unique(pairs):
        result = {}
        for key, value in pairs:
            if key in result or not value.strip():
                raise ValueError(f'Duplicate or empty translation: {key}')
            result[key] = value
        return result

    def compare(zh, en):
        if zh.keys() != en.keys():
            raise ValueError(f'Missing translations: {zh.keys() ^ en.keys()}')
        for key in zh:
            def tokens(text):
                return sorted(re.findall(r'\{\d+\}|%\d+\$[a-z]', text))
            if tokens(zh[key]) != tokens(en[key]):
                raise ValueError(f'Placeholder mismatch: {key}')

    def desktop(code):
        lines = (res / f'i18n/messages_{code}.properties').read_text('utf-8').splitlines()
        return unique(line.split('=', 1) for line in lines if line and not line.startswith('#'))

    def compose(folder):
        nodes = ET.parse(main / 'composeResources' / folder / 'strings.xml').getroot()
        return unique((node.attrib['name'], node.text or '') for node in nodes)

    zh, en = desktop('zh'), desktop('en')
    compare(zh, en)
    compare(compose('values'), compose('values-en'))
    def ime(folder):
        nodes = ET.parse(ROOT / 'qadb-agent-ime/src/main/res' / folder / 'strings.xml').getroot()
        return unique((node.attrib['name'], node.text or '') for node in nodes)
    compare(ime('values-zh'), ime('values'))
    keys = set()
    for file in (main / 'kotlin').rglob('*.kt'):
        keys.update(re.findall(r'\btr\("([^"]+)"', file.read_text('utf-8')))
    if keys != zh.keys():
        raise ValueError(f'Unresolved or unused desktop messages: {keys ^ zh.keys()}')

    def commands(suffix):
        items = json.loads((res / f'adb_commands{suffix}.json').read_text('utf-8'))
        return unique((item['id'], json.dumps({key: val for key, val in item.items()
                                               if key not in ('title', 'description', 'hints')},
                                              sort_keys=True)) for item in items)

    if commands('') != commands('_en'):
        raise ValueError('Language must not change the behavior of an ADB command')


def verify(tag=None):
    verify_translations()
    helper = ROOT / 'qadb-agent-ime/release/qadb-agent-ime.apk'
    if hashlib.sha256(helper.read_bytes()).hexdigest() != helper.with_suffix('.sha256').read_text().strip():
        raise ValueError('Input helper APK does not match its release checksum')
    source = (ROOT / 'composeApp/build.gradle.kts').read_text(encoding='utf-8')
    match = re.search(r'val appVersion = "(\d+\.\d+\.\d+)"', source)
    if not match:
        raise ValueError('Missing three-part appVersion')
    version = match.group(1)
    if tag and tag != f'v{version}':
        raise ValueError(f'Tag {tag} does not match appVersion v{version}')
    if not (ROOT / f'CHANGELOG-v{version}.md').is_file():
        raise ValueError(f'Missing release notes for {version}')
    integration = ROOT / 'integrations/artemis'
    manifest = json.loads((integration / 'runtime-manifest.json').read_text(encoding='utf-8'))
    lock = json.loads((integration / 'upstream.lock.json').read_text(encoding='utf-8'))
    if manifest['upstream'] != {key: lock['upstream'][key] for key in ('repository', 'commit')}:
        raise ValueError('Artemis upstream pins disagree')
    for item in manifest['patches'] + manifest['bridge']['payload']:
        if hashlib.sha256((integration / item['path']).read_bytes()).hexdigest() != item['sha256']:
            raise ValueError(f'Runtime checksum mismatch: {item["path"]}')
    print(f'Release metadata verified: {version}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--tag')
    verify(parser.parse_args().tag)

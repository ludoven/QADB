"""Smoke-test the actual release jars, including SQLite JNI (requires a JDK)."""
import argparse
import os
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
import zipfile

SOURCE = '''
import java.sql.*;
public class DistributionSmoke {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.Function");
        Class.forName("org.sqlite.JDBC");
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             Statement statement = connection.createStatement()) {
            statement.execute("create table smoke (value text)");
            statement.execute("insert into smoke values ('QADB 中文')");
            try (ResultSet result = statement.executeQuery("select value from smoke")) {
                if (!result.next() || !"QADB 中文".equals(result.getString(1))) {
                    throw new AssertionError("SQLite Unicode round trip failed");
                }
            }
        }
        System.out.println("Packaged SQLite JNI and Unicode round trip passed");
    }
}
'''


def verify(app: Path):
    # jpackage uses different application layouts across operating systems.
    candidates = [app / 'app', app / 'lib/app', app / 'Contents/app']
    jars = next((path for path in candidates if (path / 'composeApp-desktop.jar').is_file()), None)
    if jars is None:
        raise ValueError(f'Packaged desktop jar not found under {app}')
    with zipfile.ZipFile(jars / 'composeApp-desktop.jar') as archive:
        for resource in ('qadb/qadb-agent-ime.apk', 'qadb/qadb-icon-helper.jar',
                         'i18n/messages_zh.properties', 'i18n/messages_en.properties'):
            if archive.getinfo(resource).file_size == 0:
                raise ValueError(f'Empty bundled resource: {resource}')
    java_home = Path(os.environ['JAVA_HOME'])
    suffix = '.exe' if os.name == 'nt' else ''
    with TemporaryDirectory(prefix='qadb-distribution-smoke-') as directory:
        source = Path(directory) / 'DistributionSmoke.java'
        source.write_text(SOURCE, encoding='utf-8')
        subprocess.run([str(java_home / f'bin/javac{suffix}'), '-encoding', 'UTF-8', str(source)], check=True)
        subprocess.run([str(java_home / f'bin/java{suffix}'), '-cp',
                        str(jars / '*') + os.pathsep + directory, 'DistributionSmoke'], check=True)
    print('Release distribution resources verified')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('app', type=Path)
    verify(parser.parse_args().app.resolve())

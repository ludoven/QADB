"""Test patched model routing without provider requests or Artemis dependencies."""
from __future__ import annotations
import ast
import json
import os
from pathlib import Path
import unittest
from unittest.mock import patch


def load_contract(checkout: Path):
    source = checkout / "artemis/config/llm.py"
    tree = ast.parse(source.read_text(encoding="utf-8"))
    functions = [node for node in tree.body if isinstance(node, ast.FunctionDef)
                 and node.name in {"parse_llm_config", "_expand_default_into_nodes"}]
    if len(functions) != 2:
        raise RuntimeError("Pinned model configuration functions are missing")
    class Config:
        @staticmethod
        def model_validate(value):
            return value
    namespace = {"json": json, "os": os, "LLMConfig": Config}
    exec(compile(ast.Module(body=functions, type_ignores=[]), str(source), "exec"), namespace)
    return namespace["parse_llm_config"]


class ManagedModelConfigTest(unittest.TestCase):
    parser = None

    def test_selected_model_is_used_by_all_nodes_and_fallbacks(self):
        configuration = {"default": {"provider": "openai", "model": "qadb-selected",
            "fallback": {"provider": "openai", "model": "qadb-selected"}}}
        with patch.dict(os.environ, {"QADB_ARTEMIS_LLM_CONFIG": json.dumps(configuration)}):
            result = type(self).parser()
        nodes = [value for name, value in result.items() if name != "utils"] + list(result["utils"].values())
        self.assertIn("validator_pixel_safety_net", result)
        for node in nodes:
            self.assertEqual("qadb-selected", node["model"])
            self.assertEqual("openai", node["provider"])
            self.assertEqual("qadb-selected", node["fallback"]["model"])

    def test_invalid_managed_configuration_never_loads_checkout_defaults(self):
        with patch.dict(os.environ, {"QADB_ARTEMIS_LLM_CONFIG": "invalid-json"}):
            with self.assertRaises(json.JSONDecodeError):
                type(self).parser()


def run(checkout: Path) -> bool:
    ManagedModelConfigTest.parser = staticmethod(load_contract(checkout))
    return unittest.TextTestRunner(verbosity=1).run(
        unittest.defaultTestLoader.loadTestsFromTestCase(ManagedModelConfigTest)
    ).wasSuccessful()

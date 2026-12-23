"""Validate the clean Maven output against mandatory JUnit method names."""
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile

root = Path("target")
seen = set()
for report in (root / "surefire-reports").glob("TEST-*.xml"):
    suite = ElementTree.parse(report).getroot()
    cases = suite.findall("testcase")
    if not cases or int(suite.attrib["tests"]) != len(cases):
        raise SystemExit(f"Empty or inconsistent report {report}")
    if any(int(suite.attrib[key]) for key in ("skipped", "failures", "errors")):
        raise SystemExit(f"Unsuccessful suite {report}")
    for case in cases:
        if any(case.find(key) is not None for key in ("failure", "error", "skipped")):
            raise SystemExit(f"Unsuccessful case in {report}")
        seen.add(case.attrib["classname"] + "#" + case.attrib["name"])

required = set(Path(".github/mandatory.txt").read_text(encoding="utf8").split())
if not required or required - seen:
    raise SystemExit(f"Missing mandatory tests: {sorted(required - seen)}")

jar, = root.glob("delivery-*.jar")
with ZipFile(jar) as archive:
    if archive.testzip():
        raise SystemExit("Corrupt artifact")
    for name in ("api/DeliveryExecution", "submission/InMemoryRegistry",
                 "retry/DeliveryRunner", "status/StatusStore", "status/CallbackRunner"):
        if not archive.read("org/hep/delivery/" + name + ".class").startswith(b"\xca\xfe\xba\xbe"):
            raise SystemExit(f"Invalid class {name}")
print(f"Validated {len(required)} required tests and {jar.name}")

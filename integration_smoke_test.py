"""Exercise production handlers with isolated fakes. No server or Maven required."""
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parent
sources = [str(p) for folder in ("src/main/java", "offline")
           for p in (ROOT / folder).rglob("*.java")]

with tempfile.TemporaryDirectory(prefix="rainbow-smoke-") as temp:
    classes = Path(temp) / "classes"
    subprocess.run(["javac", "-encoding", "UTF-8", "-d", str(classes), *sources], check=True)
    for suite in ("AdapterSmoke", "JoinSmoke"):
        subprocess.run(["java", "-DtestDataFolder=" + temp, "-cp", str(classes),
                        "dev.rname." + suite], check=True)

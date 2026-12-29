"""Compile the 1.1.0 and current Birdflop classes separately and compare their exact outputs."""
from pathlib import Path
import subprocess, tempfile
root=Path(__file__).resolve().parent
old=root/'regression_baseline/BirdflopGradient.java'
new=root/'src/main/java/dev/rname/BirdflopGradient.java'
assert old.read_bytes().replace(b'package dev.rainbow.rname;', b'package dev.rname;', 1)==new.read_bytes(), 'The gradient source changed since 1.1.0!'
runner=r'''package dev.rname;
public class GradientComparisonRunner {
  public static void main(String[] args) {
    String[] extra = {"", "Steve", "Cool Name", "M M", "M  M", "M\\tM", "M\\nM", "M\\u00a0M", "M-M_M", "&lHello", "§lHello", "hypixelnet", "abcdefghijklmnopqrstuvwxyz"};
    for (String s : extra) System.out.println(BirdflopGradient.apply(s).replace("\\n", "\\\\n").replace("\\t", "\\\\t"));
    for (int n=1;n<=1024;n++) System.out.println(BirdflopGradient.apply("M".repeat(n)));
  }
}
'''
with tempfile.TemporaryDirectory(prefix='rname-compare-') as temp:
  temp=Path(temp)
  outputs=[]
  for label,src in [('original',old),('final',new)]:
    work=temp/label
    work.mkdir()
    java=work/'BirdflopGradient.java'
    java.write_bytes(src.read_bytes())
    run=work/'GradientComparisonRunner.java'
    package = 'dev.rainbow.rname' if label == 'original' else 'dev.rname'
    run.write_text(runner.replace('package dev.rname;', 'package '+package+';'),encoding='utf-8')
    cp=subprocess.run(['javac','-encoding','UTF-8','-d',str(work),str(java),str(run)],capture_output=True,text=True)
    if cp.returncode: raise RuntimeError(label+': '+cp.stderr)
    cp=subprocess.run(['java','-cp',str(work),package+'.GradientComparisonRunner'],capture_output=True,text=True)
    if cp.returncode: raise RuntimeError(label+': '+cp.stderr)
    outputs.append(cp.stdout)
  assert outputs[0]==outputs[1],'The first and final implementations generate different output!'
  print('PASS: original vs final gradient source identical except for package and 1,037 full-output strings matched')

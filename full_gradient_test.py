"""Runs an independent exact-match Java gradient fixture audit without Maven."""
from pathlib import Path
import subprocess,tempfile
root=Path(__file__).resolve().parent
runner='''package dev.rname;
import java.nio.file.*;import java.util.*;import java.util.regex.*;
public class GradientFixtureRunner {
 public static void main(String[] args)throws Exception {
  int cases=0,values=0;Pattern p=Pattern.compile("&#([0-9A-F]{6})");
  for(String line:Files.readAllLines(Path.of(args[0]))) {
   if(line.isBlank()||line.startsWith("#"))continue;
   String[] pair=line.split("\\\\|",2);int n=Integer.parseInt(pair[0]);
   Matcher match=p.matcher(BirdflopGradient.apply("M".repeat(n)));
   List<String> actual=new ArrayList<>();while(match.find())actual.add(match.group(1));
   String expected=pair[1];String found=String.join(",",actual);
   if(!found.equals(expected))throw new AssertionError("Mismatch length="+n+"\\nexpected="+expected+"\\nactual="+found);
   if(actual.size()!=n)throw new AssertionError("Wrong token count");
   cases++;values+=n;
  }
  if(cases!=44||values!=1021)throw new AssertionError("Unexpected fixture dataset");
  for(int n=7;n<=1024;n++){
   Matcher m=p.matcher(BirdflopGradient.apply("M".repeat(n)));
   int count=0;String first=null,last=null;
   while(m.find()){if(first==null)first=m.group(1);last=m.group(1);count++;}
   if(count!=n||!"EC8C8C".equals(first)||!"EEA0FF".equals(last))throw new AssertionError("Boundary failure at "+n);
  }
  if(!BirdflopGradient.apply("M\\u00a0M").equals("&#FFC58BM\\u00a0&#A39AFFM"))throw new AssertionError("NBSP mismatch");
  System.out.printf("PASS %d observed length fixtures, %d exact RGB values, 1018 length boundary tests, NBSP output%n",cases,values);
 }
}'''
with tempfile.TemporaryDirectory(prefix='gradient-fixtures-') as d:
 d=Path(d);r=d/'GradientFixtureRunner.java';r.write_text(runner)
 cls=d/'classes';cls.mkdir()
 files=[root/'src/main/java/dev/rname/BirdflopGradient.java',r]
 p=subprocess.run(['javac','--release','17','-d',str(cls),*map(str,files)],capture_output=True,text=True)
 if p.returncode:raise RuntimeError(p.stderr)
 fixtures=root/'src/test/resources/observed-rgb-fixtures.txt'
 p=subprocess.run(['java','-cp',str(cls),'dev.rname.GradientFixtureRunner',str(fixtures)],capture_output=True,text=True)
 print(p.stdout.strip())
 if p.returncode:raise RuntimeError(p.stderr)

package dev.scriptable.android;
import java.io.*;
import java.nio.file.*;
import java.util.Arrays;
public final class MediaRangeSmoke {
  static void require(boolean pass) { if(!pass) throw new AssertionError(); }
  public static void main(String[] args) throws Exception {
    File file=File.createTempFile("media-range", ".bin");
    try {
      Files.write(file.toPath(),new byte[]{0,1,2,3,4,5,6,7,8,9});
      String[] headers={null,"bytes=2-5","bytes=7-","bytes=-3","bytes=8-99","bytes=-99"};
      long[][] expected={{0,9},{2,5},{7,9},{7,9},{8,9},{0,9}};
      for(int i=0;i<headers.length;i++) { MediaRange r=MediaRange.parse(headers[i],10); require(r!=null&&r.start==expected[i][0]&&r.end==expected[i][1]); try(InputStream in=r.open(file)){byte[] all=in.readAllBytes();require(all.length==r.length());require(all[0]==r.start&&all[all.length-1]==r.end);} }
      for(String bad:new String[]{"bytes=10-","bytes=3-2","bytes=-0","bytes=0-1,4-5","bad","bytes=99999999999999999999-"})require(MediaRange.parse(bad,10)==null);
      require(MediaRange.parse("bytes=0-",0)==null);require(MediaRange.parse(null,0).length()==0);
      try(InputStream in=MediaRange.parse("bytes=2-5",10).open(file)){require(in.skip(2)==2);require(in.read()==4);require(in.read()==5);require(in.read()==-1);}
      System.out.println("MediaRange: 15 cases passed");
    } finally {file.delete();}
  }
}

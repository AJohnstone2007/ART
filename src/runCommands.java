import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.channels.FileChannel;
import java.time.format.DateTimeFormatter;

class runCommands {

  DateTimeFormatter dtf = DateTimeFormatter.ofPattern("YYYY-MM-dd,HH:mm:ss");
  int line = 1;
  static String logFileName = "log.csv";

  //@formatter:off
  static String[][] commands = {
//      {"BNF"},
      {"sppfgssMake.bat", "bnf1", "S ::= 'a' B 'c'   B ::= 'b'",                     "S ::= 'z'",                                                  "abc"},
//      {"sppfgssMake.bat", "bnf2", "S ::= 'a' B 'c'   B ::= 'b' ^^^| #",              "S::='z'",                                                  "ac"},
//      {"sppfgssMake.bat", "bnf3", "S ::= 'a' B 'c'   B ::= 'b' ^^^| #",              "S::='z'",                                                  "abc"},
//
//      {"Do-first parentheses non-nullable body"},
//      {"sppfgssMake.bat", "dof1", "S ::= 'a' ( B ) 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b'",                    "abc"},
//
//      {"Do-first parentheses nullable body"},
//      {"sppfgssMake.bat", "dofN1", "S ::= 'a' ( B ) 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b' ^^^| #",             "ac"},
//      {"sppfgssMake.bat", "dofN2", "S ::= 'a' ( B ) 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b' ^^^| #",             "abc"},
//
//      {"Optional non-nullable body"},
//      {"sppfgssMake.bat", "opt1", "S ::= 'a' ( B )? 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b'",             "ac"},
//      {"sppfgssMake.bat", "opt2", "S ::= 'a' ( B )? 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b'",             "abc"},
//
//      {"Optional nullable body"},
//      {"sppfgssMake.bat", "optN1", "S ::= 'a' ( B )? 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b' ^^^| #",      "ac"},
//      {"sppfgssMake.bat", "optN2", "S ::= 'a' ( B )? 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b' ^^^| #",      "abc"},
//
//      {"Positive closure non-nullable body"},
//      {"sppfgssMake.bat", "pos1", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abc"},
//      {"sppfgssMake.bat", "pos2", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abbc"},
//      {"sppfgssMake.bat", "pos3", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abbbc"},
//
//      {"Positive closure nullable body"},
//      {"sppfgssMake.bat", "posN1", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "ac"},
//      {"sppfgssMake.bat", "posN2", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abc"},
//      {"sppfgssMake.bat", "posN3", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abbc"},
//      {"sppfgssMake.bat", "posN4", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abbbc"},
//
//      {"Kleene closure non-nullable body"},
//      {"sppfgssMake.bat", "kln1", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "ac"},
//      {"sppfgssMake.bat", "kln2", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abc"},
//      {"sppfgssMake.bat", "kln3", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abbc"},
//      {"sppfgssMake.bat", "kln4", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abbbc"},
//
//      {"Kleene closure nullable body"},
//      {"sppfgssMake.bat", "klnN1", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "ac"},
//      {"sppfgssMake.bat", "klnN2", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abc"},
//      {"sppfgssMake.bat", "klnN3", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abbc"},
//      {"sppfgssMake.bat", "klnN4", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abbbc"}
  };
  //@formatter:on

  public static void main(String[] args) throws IOException, InterruptedException {
    new runCommands(new File(logFileName));
  }

  runCommands(File logFile) throws IOException, InterruptedException {
    System.out.println("Running...");
    for (var c : commands)
      if (c.length == 1)
        System.out.println(c[0]);
      else
        execute(logFile, c);
    System.out.println("End - see " + logFileName + " for log");
  }

  static void fatal(String msg) {
    System.out.println(msg);
    System.exit(0);
  }

  void appendTo(File f, String string) throws IOException {
    var fw = new FileWriter(f, true);
    fw.write(string);
    fw.close();
  }

  void fileCat(String dstFilename, File... files) throws IOException {
    FileChannel dst = new FileOutputStream(dstFilename).getChannel();
    for (var file : files) {
      FileChannel src = new FileInputStream(file).getChannel();
      src.transferTo(0, src.size(), dst);
      src.close();
    }
    dst.close();
  }

  String getFileType(String filename) {
    return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
  }

  void execute(File log, String... command) throws IOException, InterruptedException {
    System.out.println("Executing:");
    int i = 1;
    for (var s : command)
      System.out.println(i++ + ": " + s);
    System.out.println();
    ProcessBuilder pb = new ProcessBuilder(command); // Launch and wait for command process
    pb.redirectErrorStream(true);
    pb.redirectOutput(Redirect.appendTo(log));
    System.out.println(pb);
    Process p = pb.start();
    p.waitFor();
  }

  File empty[] = new File[0];

  File[] getFiles(String directory) {
    var tmp = new File(directory).listFiles();
    return tmp == null ? empty : tmp;
  }
}

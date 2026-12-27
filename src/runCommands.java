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
      {"BNF"},
      {"sppfgssMake1.bat", "bnf1", "S ::= 'a' B 'c'   B ::= 'b'",                     "abc"},
      {"sppfgssMake1.bat", "bnf2", "S ::= 'a' B 'c'   B ::= 'b' ^^^| #",              "ac"},
      {"sppfgssMake1.bat", "bnf3", "S ::= 'a' B 'c'   B ::= 'b' ^^^| #",              "abc"},

      {"Do-first parentheses non-nullable body"},
      {"sppfgssMake2.bat", "dof1", "S ::= 'a' ( B ) 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b'",                    "abc"},

      {"Do-first parentheses nullable body"},
      {"sppfgssMake2.bat", "dofN1", "S ::= 'a' ( B ) 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b' ^^^| #",             "ac"},
      {"sppfgssMake2.bat", "dofN2", "S ::= 'a' ( B ) 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B   B ::= 'b' ^^^| #",             "abc"},

      {"Optional non-nullable body"},
      {"sppfgssMake2.bat", "opt1", "S ::= 'a' ( B )? 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b'",             "ac"},
      {"sppfgssMake2.bat", "opt2", "S ::= 'a' ( B )? 'c'   B ::= 'b'",                "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b'",             "abc"},

      {"Optional nullable body"},
      {"sppfgssMake2.bat", "optN1", "S ::= 'a' ( B )? 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b' ^^^| #",      "ac"},
      {"sppfgssMake2.bat", "optN2", "S ::= 'a' ( B )? 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B ^^^| #   B ::= 'b' ^^^| #",      "abc"},

      {"Positive closure non-nullable body"},
      {"sppfgssMake2.bat", "pos1", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abc"},
      {"sppfgssMake2.bat", "pos2", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abbc"},
      {"sppfgssMake2.bat", "pos3", "S ::= 'a' ( B )+ 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b'",           "abbbc"},

      {"Positive closure nullable body"},
      {"sppfgssMake2.bat", "posN1", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "ac"},
      {"sppfgssMake2.bat", "posN2", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abc"},
      {"sppfgssMake2.bat", "posN3", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abbc"},
      {"sppfgssMake2.bat", "posN4", "S ::= 'a' ( B )+ 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| B   B ::= 'b' ^^^| #",    "abbbc"},

      {"Kleene closure non-nullable body"},
      {"sppfgssMake2.bat", "kln1", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "ac"},
      {"sppfgssMake2.bat", "kln2", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abc"},
      {"sppfgssMake2.bat", "kln3", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abbc"},
      {"sppfgssMake2.bat", "kln4", "S ::= 'a' ( B )* 'c'   B ::= 'b'",               "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b'",           "abbbc"},

      {"Kleene closure nullable body"},
      {"sppfgssMake2.bat", "klnN1", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "ac"},
      {"sppfgssMake2.bat", "klnN2", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abc"},
      {"sppfgssMake2.bat", "klnN3", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abbc"},
      {"sppfgssMake2.bat", "klnN4", "S ::= 'a' ( B )* 'c'   B ::= 'b' ^^^| #",        "S ::= 'a' Z 'c'   Z ::= B Z ^^^| #   B ::= 'b' ^^^| #",    "abbbc"}
  };
  //@formatter:on

  public static void main(String[] args) throws IOException, InterruptedException {
    new runCommands(new File(logFileName));
  }

  runCommands(File logFile) throws IOException, InterruptedException {
    System.out.println("Running...");
    for (var c : commands)
      if (c.length == 1)
        System.out.println("\\subsection{" + c[0] + "}");
      else if (c.length == 4)
        System.out.println("\\sppfgsssingle" + "{" + texify(c[2]) + "}" + "{" + c[3] + "}" + "{" + c[1] + "bnfsppf.pdf}" + "{" + c[1] + "bnfgss.pdf}");
      else
        System.out.println("\\sppfgssdouble" + "{" + texify(c[2]) + "}" + "{" + texify(c[3]) + "}" + "{" + c[4] + "}" + "{" + c[1] + "ebnfsppf.pdf}" + "{"
            + c[1] + "ebnfgss.pdf}" + "{" + c[1] + "bnfsppf.pdf}" + "{" + c[1] + "bnfgss.pdf}" + "\n\\clearpage");

    for (var c : commands)
      if (c.length == 1)
        System.out.println(c[0]);
      else
        execute(logFile, c);
    System.out.println("End - see " + logFileName + " for log");
  }

  private String texify(String string) {
    String newString = new String(string);
    newString = newString.replaceAll("'", "");
    newString = newString.replaceAll("\\^", "");
    newString = newString.replaceAll("#", "\\\\#");
    newString = newString.replaceAll("\\|", "\\\\mid");
    newString = newString.replaceAll("\\|", "\\\\mid");

    int start = 0;
    boolean found;
    do {
      found = false;
      for (int i = start; i < newString.length(); i++)
        if (newString.charAt(i) == ':') {
          newString = newString.substring(0, i - 2) + "\\quad " + newString.substring(i - 2);

          start = i + 8;
          found = true;
          break;
        }
    } while (found);
    return newString;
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
    System.out.print("Executing: ");
    boolean first = true;
    for (var s : command) {
      System.out.print((first ? "" : ", ") + s);
      first = false;
    }
    System.out.println();
    ProcessBuilder pb = new ProcessBuilder(command); // Launch and wait for command process
    pb.redirectErrorStream(true);
    pb.redirectOutput(Redirect.appendTo(log));
    Process p = pb.start();
    p.waitFor();
  }

  File empty[] = new File[0];

  File[] getFiles(String directory) {
    var tmp = new File(directory).listFiles();
    return tmp == null ? empty : tmp;
  }
}

package uk.ac.rhul.cs.csle.art.fx;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.DrawMode;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.Shape3D;
import javafx.scene.shape.TriangleMesh;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Screen;
import javafx.stage.Stage;
import uk.ac.rhul.cs.csle.art.cfg.AbstractParser;
import uk.ac.rhul.cs.csle.art.cfg.gll.GLLBaseLine;
import uk.ac.rhul.cs.csle.art.cfg.lexer.AbstractLexer;
import uk.ac.rhul.cs.csle.art.cfg.lexer.LexerBaseLine;
import uk.ac.rhul.cs.csle.art.fx.sandbox.AleroJavaSandbox;
import uk.ac.rhul.cs.csle.art.script.ScriptInterpreter;
import uk.ac.rhul.cs.csle.art.term.ITerms;
import uk.ac.rhul.cs.csle.art.term.mesh.AleroMesh;
import uk.ac.rhul.cs.csle.art.util.Util;

public class Alero extends Application {

  /**********************************************************************************************************
   *
   * Initialisation, window creation and access
   *
   **********************************************************************************************************/
  private static Stage textStage;
  private static Stage graphicsStage;
  private static EditorWithConsoleWindow tw;
  private static GraphicsWindow gw;
  public boolean recording = true;
  public static AleroMesh currentMesh = null;
  private static File workingDirectory = new File(System.getProperty("user.home"));

  private static ScriptInterpreter artScriptInterpreter;
  private final static AbstractLexer aleroLexer = new LexerBaseLine();
  private final static AbstractParser aleroParser = new GLLBaseLine(false);

  Scanner keyboard = new Scanner(System.in);

  @Override
  public void start(Stage primaryStage) {
    /* 0. Set Trace and error levels */
    Util.traceLevel = Util.errorLevel = 10;
    /* 1. Read and process alero language specification */
    String aleroSpecificationFilename = "uk/ac/rhul/cs/csle/art/fx/aleroSpecification.art";
    var stream = getClass().getClassLoader().getResourceAsStream(aleroSpecificationFilename);
    if (stream == null) Util.fatal("Unable to open Alero specification as " + aleroSpecificationFilename);
    try {
      artScriptInterpreter = new ScriptInterpreter(new String(stream.readAllBytes()));
    } catch (IOException e) {
      Util.fatal("Unable to read Alero specification from " + aleroSpecificationFilename);
    }
    artScriptInterpreter.normaliseAll();
    /*
     * Argument processing
     */
    var unamedArgs = getParameters().getUnnamed();
    DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d yyyy hh:mm a");
    boolean fileError = false;
    String fileContents = "/* New alero script: " + LocalDateTime.now().format(format) + " */\n	";
    String filename = unamedArgs.size() == 0 ? null : unamedArgs.get(0);
    try {
      if (filename != null) fileContents = readFile(filename);
    } catch (AleroException e) {
      fileError = true;
    }

    final int windowsKluge = 7; // This is a fudge factor for Windows 10 and 11 where invisible framing still takes 7 pixels horizontally and 5 vertically

    Rectangle2D screen = Screen.getPrimary().getBounds();
    graphicsStage = new Stage();
    gw = new GraphicsWindow(graphicsStage, 800 - 3 * windowsKluge, 0, screen.getWidth() - 800 + 4 * windowsKluge, screen.getHeight(), "Alero graphics",
        new MenuBuilderAlero(), 500.0);
    textStage = primaryStage;
    tw = new EditorWithConsoleWindow(textStage, -windowsKluge, 0, 800, screen.getHeight(), "Alero text", new MenuBuilderAlero(), fileContents);
    if (fileError) console("Error: unable to read input file " + filename);
    run();
    console("Running test code");
    try {
      // currentMesh = new AleroMesh(new File("c:/adrian/eclipse/art/cubeBinary.stl"));
      currentMesh = new AleroMesh(new File("c:/adrian/eclipse/art/dv.stl"));
      currentMesh.centreBoundingBox();
      addMesh(currentMesh);
    } catch (Exception e) {
      console("Exception during STL import" + e.getMessage());
    }

  }

  public String readFile(String filename) throws AleroException {
    String inputString = "";
    try {
      byte[] encoded = Files.readAllBytes(Paths.get(filename));
      inputString = Charset.forName("ISO-8859-1").newDecoder().decode(ByteBuffer.wrap(encoded)).toString();
    } catch (FileNotFoundException ex) {
      throw new AleroException("Unable to open input file " + filename + "\n");
    } catch (CharacterCodingException e) {
      throw new AleroException("Encoding error in input file " + filename + "\n");
    } catch (IOException e) {
      throw new AleroException("I/O error whilst attempting to read input file " + filename + "\n");
    }
    return inputString;
  }

  public static void console(String str) {
    tw.printConsole(str);
  }

  public static void consoleln(String str) {
    tw.printConsole(str);
    tw.printConsole("\n");
  }

  public static void code(String str) {
    tw.insertCode(str);
  }

  public static void codeln(String str) {
    tw.insertCode(str);
    tw.insertCode("\n");
  }

  public static void addPart(Node node) {
    gw.world.getChildren().add(node);
  }

  /**********************************************************************************************************
   *
   * Scaling factors for common modelling regimes
   *
   **********************************************************************************************************/
  public static double scaleFactor1 = 1; // Full size
  public static double scaleFactor10mm = 30.6; // Greenly Gauge 1 - 10mm to the foot
  public static double scaleFactor32 = 32; // 1:32 Gauge 1
  public static double scaleFactor7mm = 43.5; // UK O or zero gauge 7mm to the foot
  public static double scaleFactor4mm = 76.2; // UK OO and HO 4mm to the foot
  public static double scaleFactor2mm = 152; // 2mm to the foot
  public static double scaleFactorBritishNGauge = 148; // UK N gauge

  /**********************************************************************************************************
   *
   * Utility functions for managing imperial to metric conversion with scaling
   *
   **********************************************************************************************************/
  public static final double mmPerInch = 25.4;

  public static boolean snapping = false;
  public static double snapGrid = 10.0;

  public static double snap(double x) {
    return snapping ? Math.round(x * snapGrid) / snapGrid : x;
  }

  public static double fi(double feet, double inches) {
    return snap((feet * 12 + inches) * mmPerInch / scaleFactor);
  }

  public static double i(double inches) {
    return snap(inches * mmPerInch / scaleFactor);
  }

  public static double mm(double millimetres) {
    return snap(millimetres / scaleFactor);
  }

  /**********************************************************************************************************
   *
   * Utility function for managing scaling directly from drawings or photographs
   *
   **********************************************************************************************************/
  public static double dmm(double millimetres) {
    return mm(millimetres * scaleFactor);
  }

  /**********************************************************************************************************
   *
   * Materials
   *
   **********************************************************************************************************/
  public static final PhongMaterial materialRed = new PhongMaterial(Color.RED);
  public static final PhongMaterial blueMaterial = new PhongMaterial(Color.BLUE);
  public static final PhongMaterial greenMaterial = new PhongMaterial(Color.GREEN);
  public static final PhongMaterial steelMaterial = new PhongMaterial(Color.SILVER);
  public static final PhongMaterial plywoodMaterial = new PhongMaterial(Color.WHEAT);
  public static final PhongMaterial sleeperMaterial = new PhongMaterial(Color.SADDLEBROWN);

  /**********************************************************************************************************
   *
   * Defaults
   *
   **********************************************************************************************************/
  public static double scaleFactor = scaleFactor32; // Default scale factor
  public static double gauge = fi(4, 8.5); // Default to standard gauge

  /**********************************************************************************************************
   *
   * Menu despatcher
   *
   * @throws Exception
   *
   **********************************************************************************************************/
  public static void menuAction(String s) throws Exception {
    FileChooser fileChooser;
    File file;
    switch (s) {
    case "_Run":
      run();
      break;
    case "E_xit":
      exit();
      break;
    case "_Import":
      fileChooser = new FileChooser();
      fileChooser.setTitle("Import mesh file");
      fileChooser.setInitialDirectory(workingDirectory);
      fileChooser.getExtensionFilters().addAll(new ExtensionFilter("Mesh Files (*.stl)", "*.stl"), new ExtensionFilter("All Files", "*.*"));
      file = fileChooser.showOpenDialog(textStage);
      if (file != null) {
        workingDirectory = file.getParentFile();
        consoleln("import(\"" + file.getPath() + "\")\n");
        codeln("import(\"" + file.getPath() + "\")\n");
        try {
          currentMesh = new AleroMesh(file);
          addMesh(currentMesh);
        } catch (Exception e) {
          console("Exception during STL import: " + e.getMessage());
        }
      }
      break;
    case "_Export":
      fileChooser = new FileChooser();
      fileChooser.setTitle("Export mesh file");
      fileChooser.setInitialDirectory(workingDirectory);
      fileChooser.getExtensionFilters().addAll(new ExtensionFilter("Mesh Files (*.stl)", "*.stl"), new ExtensionFilter("All Files", "*.*"));
      file = fileChooser.showOpenDialog(textStage);
      if (file != null) {
        workingDirectory = file.getParentFile();
        try {
          currentMesh.toBinaryFile(file.getPath());
        } catch (IOException e) {
          console("Export: file write error");
        }
      }
      break;
    case "_Normalise":
      fileChooser = new FileChooser();
      fileChooser.setTitle("Normalise mesh file");
      fileChooser.setInitialDirectory(workingDirectory);
      fileChooser.getExtensionFilters().addAll(new ExtensionFilter("Mesh Files (*.stl)", "*.stl"), new ExtensionFilter("All Files", "*.*"));
      file = fileChooser.showOpenDialog(textStage);
      if (file != null) {
        workingDirectory = file.getParentFile();
        consoleln("normalise(\"" + file.getPath() + "\")\n");
        codeln("normalise(\"" + file.getPath() + "\")\n");
        try {
          currentMesh = new AleroMesh(file);
          addMesh(currentMesh);
        } catch (Exception e) {
          console("Normalise: file read or format error");
        }
        currentMesh.computeBoundingBox();
        tw.printConsole("stl: bounding box (" + currentMesh.minX + ", " + currentMesh.minY + ", " + currentMesh.minZ + "), (" + currentMesh.maxX + ", "
            + currentMesh.maxY + ", " + currentMesh.maxZ + ")\n");
        double pointDensity = (currentMesh.getPoints().size()) / currentMesh.volume();
        tw.printConsole("stl: volume " + currentMesh.volume() + " contains " + currentMesh.getPoints().size() + " points at density " + pointDensity + "\n");
        if (pointDensity > 100) {
          tw.printConsole("stl: auto automatic rescaling from inches to mm");
          currentMesh.scale(25.4f, 25.4f, 25.4f);
        }
        currentMesh.centreBoundingBox();
        currentMesh.computeBoundingBox();
        tw.printConsole("stl: bounding box after rescale and centring (" + currentMesh.minX + ", " + currentMesh.minY + ", " + currentMesh.minZ + "), ("
            + currentMesh.maxX + ", " + currentMesh.maxY + ", " + currentMesh.maxZ + ")\n");

        try {
          currentMesh.toBinaryFile(file.getPath() + ".nor");
        } catch (IOException e) {
          console("Normalise: file write error");
        }
      }
      break;
    case "_JavaSandbox":
      try {
        new AleroJavaSandbox();
      } catch (AleroException e) {
        e.printStackTrace();
      }
      break;

    case "_Home":
      gw.cameraHome();
      break;
    case "_Right":
      gw.cameraXNegative();
      break;
    case "_Left":
      gw.cameraXPositive();
      break;
    case "_Back":
      gw.cameraYNegative();
      break;
    case "_Front":
      gw.cameraYPositive();
      break;
    case "_Above":
      gw.cameraZNegative();
      break;
    case "_Under":
      gw.cameraZPositive();
      break;
    case "Zoom In":
      gw.cameraZoomIn();
      break;
    case "Zoom Out":
      gw.cameraZoomOut();
      break;
    case "Rotate Up":
      gw.cameraRotateXNeg();
      break;
    case "Rotate Down":
      gw.cameraRotateXPos();
      break;
    case "Rotate Left":
      gw.cameraRotateYPos();
      break;
    case "Rotate Right":
      gw.cameraRotateYNeg();
      break;
    case "Pan Up":
      gw.cameraPanYPos();
      break;
    case "Pan Down":
      gw.cameraPanYNeg();
      break;
    case "Pan Left":
      gw.cameraPanXNeg();
      break;
    case "Pan Right":
      gw.cameraPanXPos();
      break;
    case "Parallel camera":
      gw.cameraParallel();
      break;
    case "Perspective camera":
      gw.cameraPerspective();
      break;

    default:
      tw.printConsole("Action " + s + " not yet implemented\n");
    }
  }

  public static void addMesh(TriangleMesh mesh) {
    addShape3D(new MeshView(mesh));
  }

  public static void addShape3D(Shape3D meshView) {
    PhongMaterial material = new PhongMaterial(Color.BLANCHEDALMOND);
    meshView.setMaterial(material);

    // meshView.setCullFace(CullFace.NONE); // So we can see the backs of the triangles in case the winding order is incorrect - will render in black
    meshView.setCullFace(CullFace.NONE);
    meshView.setDrawMode(DrawMode.FILL);
    addNode(meshView);
  }

  public static void addNode(Node node) {
    gw.meshGroup.getChildren().add(node);
  }

  public static void exit() {
    Platform.exit();
  }

  public static void run() {
    consoleln("Run");
    aleroLexer.lex(tw.codeArea.getText(), artScriptInterpreter.currentCFGRules);
    if (aleroLexer.lexicalisations.valid()) {
      aleroParser.parse(aleroLexer.lexicalisations);
      int derivation = aleroParser.derivations.derivationAsTerm();
      console("Derivation: " + ITerms.instance.toRawString(derivation) + "\n");
      console("Result: " + ITerms.instance.toRawString(ITerms.instance.evaluateTerm(derivation)) + "\n");
    }
    // try {
    // gw.meshGroup.getChildren().clear();
    // // consoleln("Returned value " + adlInterpreter.adlInterpret(tw.codeArea.getText()).javaValue());
    // // consoleln("Top level symbols " + adlInterpreter.topLevelSymbols);
    // } catch (RuntimeException e) {
    // consoleln("Abend");
    // consoleln(e.getMessage());
    // }
  }
  // private class ADLInterpreter {
  // private final ITerms iTerms;
  // private final AbstractParser adlLexer;
  // private final AbstractParser adlParser;
  // Scanner keyboard = new Scanner(System.in);
  // public __mapChain topLevelSymbols = new __mapChain();
  //
  // public static void mainx(String[] args) {
  // System.out.println("ADL0_Alero standalone interpreter");
  // ADLInterpreter adlInterpreter = new ADLInterpreter(new ITerms());
  //
  // if (args[0] != null) try {
  // System.out.print(args[0] + ": ");
  // adlInterpreter.print(System.out, adlInterpreter.adlInterpret(Files.readString(Paths.get(args[0]))));
  // } catch (IOException e) {
  // Util.fatal("Unable to read ADL input file " + args[0]);
  // }
  // while (true) {
  // System.out.print("\n> ");
  // String input = adlInterpreter.keyboard.nextLine();
  // if (input.length() == 0) {
  // System.out.print("Exit");
  // System.exit(0);
  // }
  // adlInterpreter.print(System.out, adlInterpreter.adlInterpret(input));
  // }
  // }
  //
  // public ADLInterpreter(ITerms iTerms) {
  // this.iTerms = iTerms;
  // ScriptInterpreter artScriptInterpreter = new ScriptInterpreter(iTerms);
  // try {
  // artScriptInterpreter
  // .interpretARTScript(new String(getClass().getClassLoader().getResourceAsStream("uk/ac/rhul/cs/csle/alero/language/ADL0_Alero.art").readAllBytes()));
  // } catch (IOException e) {
  // Util.fatal("Unable to read ADL specification");
  // }
  // adlLexer = new LexerSingletonLongestMatch();
  // adlParser = new GLLBaseLine(false);
  // adlParser.cfgRules = artScriptInterpreter.currentCFGRules;
  // adlParser.cfgRules.normalise();
  // }
  //
  // public Value adlInterpret(String inputString) {
  // try {
  // adlParser.inLanguage = false;
  // adlLexer.lex(inputString, adlParser.cfgRules.lexicalKindsArray(), adlParser.cfgRules.lexicalStringsArray(), adlParser.cfgRules.whitespacesArray());
  //
  // if (adlLexer.tokens != null) {
  // adlParser.inputString = inputString;
  // adlParser.input = adlLexer.tokens;
  // adlParser.positions = adlLexer.positions;
  // adlParser.parse();
  // }
  //
  // if (adlParser.inLanguage) {
  // adlParser.chooseLongestMatch();
  // int derivationTerm = adlParser.derivationAsTerm();
  // System.out.println("ADL derivation: " + iTerms.toString(derivationTerm, true, -1, null));
  // return adlInterpretRec(derivationTerm, topLevelSymbols);
  // }
  // throw new AleroException("Syntax error");
  // } catch (
  //
  // ValueException e) {
  // Alero.consoleln(e.getMessage());
  // return new __empty();
  // }
  // }
  //
  // private int adlInterpretRec(int term, __mapChain env) {
  // System.out.println("adlInterpretRec at " + iTerms.toString(term));
  // String termSymbolString = iTerms.termSymbolString(term);
  // int children[] = iTerms.termChildren(term);
  // Value ret; // temporary which is used in some switch cases
//    //@formatter:off
//      switch (termSymbolString) { // constructors that do their own subtree handling
//      case "true": return iTerms.termBooleanTrue;
//      case "false": return iTerms.termBooleanFalse;
//      case "__char": return new __char(term);
//      case "__int32": return new __int32(term);
//      case "__real64": return new __real64(term);
//      case "__string": return new __string(term);
//      case "skip": return iTerms.done;
//      case "adl": return iTerms.valueEmpty; // Special case - only appears in derivation if the interpeted string is empty or has only whitespace
//      case "list": ret = new __list(); for (int c : children) ret.__put(adlInterpretRec(c, env)); return ret;
//      case "fix": return env.__put(new __quote(iTerms.subterm(children[0], 0)), ret = adlInterpretRec(children[1], env), true);
//      case "assign": return env.__put(new __quote(iTerms.subterm(children[0], 0)), ret = adlInterpretRec(children[1], env), false);
//      case "derefValue": return env.__get(new __quote(children[0]));
//      case "derefBinding": return new __quote(children[0]);
//      case "lambda": return createProcedure(env, children[0], children[1]);
//      case "syscall": return systemCall(adlInterpretRec(children[0],env), adlInterpretRec(children[1],env));
//      }
//
//      Value left = children.length > 0 ? adlInterpretRec(children[0], env) : null;
//      Value right = children.length > 1 ? adlInterpretRec(children[1], env) : null;
//      switch (termSymbolString) {  // constructors that use left and right variables
//      case "seq": if (left instanceof __proc) return applyProcedure(left, right, env, children); else return right;
//      case "rotate": var mesh = (AleroMesh) left.javaValue(); var r = collectVector3(right); mesh.rotateX(r[0]); mesh.rotateY(r[1]); mesh.rotateZ(r[2]); return left;
//      case "or": return left.__or(right);
//      case "xor": return left.__xor(right);
//      case "and": return left.__and(right);
//      case "eq": return left.__eq(right);
//      case "ne": return left.__ne(right);
//      case "ge": return left.__ge(right);
//      case "gt": return left.__gt(right);
//      case "le": return left.__le(right);
//      case "lt": return left.__lt(right);
//      case "cat": return left.__cat(right);
//      case "lsh": return left.__lsh(right);
//      case "rsh": return left.__rsh(right);
//      case "rol": return left.__rol(right);
//      case "ror": return left.__ror(right);
//      case "ash": return left.__ash(right);
//      case "add": if (left instanceof __mesh && right instanceof __mesh) return left.__union(right);
//                  if (left instanceof __mesh) { var s = collectVector3(right, true); ((AleroMesh) left.javaValue()).scale(s[0], s[1], s[2]); }
//                  return left.__add(right);
//      case "sub": if (left instanceof __mesh && right instanceof __mesh) return left.__difference(right); else return left.__sub(right);
//      case "mul": if (left instanceof __mesh && right instanceof __mesh) return left.__intersection(right); else return left.__mul(right);
//      case "div": return left.__div(right);
//      case "mod": return left.__mod(right);
//      case "exp": return left.__exp(right);
//      case "pos": return left.__pos();
//      case "neg": return left.__neg();
//      case "not": if (left instanceof __mesh) { Alero.addMesh((AleroMesh) left.javaValue()); return left; } else return left.__not();
//      }
//      throw new AleroException("in ADL derivation term, unimplemented constructor '" + iTerms.termSymbolString(term) + "'");
//    //@formatter:on
  // }
  //
  // private Value createProcedure(__mapChain env, int parameterTerm, int bodyTerm) {
  // System.out.println("Create procedure");
  // LinkedHashMap<Value, Value> parameters = new LinkedHashMap<>();
  // for (int i : iTerms.termChildren(parameterTerm)) {// work our way through the bindings in the map under children[0]
  // System.out.println("Processing parameter " + iTerms.toString(i));
  // Value key = adlInterpretRec(iTerms.subterm(i, 0), env);
  // System.out.println("key is " + key);
  //
  // Value boundValue = iTerms.termArity(i) == 1 ? iTerms.valueEmpty : adlInterpretRec(iTerms.subterm(i, 0, 1), env);
  // System.out.println("boundValue is " + boundValue);
  //
  // parameters.put(key, boundValue);
  // }
  //
  // var ret = new __proc(parameters, bodyTerm);
  // System.out.println("Returning " + ret);
  // return ret;
  // }
  //
  // // Watch out for functions that return functions, and thus need repeated application work
  // private Value applyProcedure(Value left, Value right, __mapChain env, int[] children) {
  // System.out.println("Apply " + left + " to " + right);
  // Value ret = iTerms.valueEmpty;
  // for (int c : children) {
  // if (ret instanceof __proc) { // ret is result of previous child
  // // System.out.println("Applying procedure");
  // __mapChain callEnv = new __mapChain(env);
  // Value argument = adlInterpretRec(c, env);
  // Iterator<Value> parameterIterator = ((__proc) ret).getParameters().keySet().iterator();
  //
  // if (argument instanceof __list) {
  // Iterator<Value> argumentIterator = ((__list) argument).javaValue().iterator();
  // while (argumentIterator.hasNext())
  // callEnv.__put(parameterIterator.next(), argumentIterator.next());
  // } else
  // callEnv.__put(parameterIterator.next(), argument); // singleton case
  //
  // // System.out.println("apply " + ret + " with argument environment " + callEnv.toStringLocal());
  //
  // ret = adlInterpretRec(((__proc) ret).getBodyTerm(), callEnv);
  // } else
  // ret = adlInterpretRec(c, env);
  // }
  // return ret; // Result of expression is the last thing computed
  // }
  //
  // private Value systemCall(Value opcode, Value argument) {
  // System.out.println("System call with opcode " + opcode + " and argument " + argument);
  // if (!(opcode instanceof __int32)) throw new AleroException("First argument of sys must be an integer");
  // int oc = ((__int32) opcode).javaValue;
  // switch (oc) {
  // case 0:
  // throw new AleroException("Plugin access not yet implemented"); // Plugin
  // case 1:
  // Alero.tw.printConsole("Sys 1: " + argument + "\n");
  // return iTerms.valueDone;
  // // case 1:
  // // return print(System.out, argument);
  // case 2:
  // return print(System.err, argument);
  // case 3:
  // return new __string(keyboard.nextLine());
  // default:
  // throw new AleroException("Illegal system opcode " + oc);
  // }
  // }
  //
  // /*
  // * This convenience method is used to collect a vector (x,y,z) represented as float ret[3] from a value
  // *
  // * The value might be a __list, in which case if it is of length 3 then we use it all, <3 we pad fron the left and >3 we throw an error
  // *
  // * The value might be a mumber, in which case we put it in the z position and pad with zeroes
  // */
  // private float[] collectVector3(Value value) {
  // return collectVector3(value, false);
  // }
  //
  // private float[] collectVector3(Value value, boolean fill) {
  // float[] ret = new float[3];
  // if (value instanceof __list) {
  // @SuppressWarnings("unchecked")
  // LinkedList<Value> jl = (LinkedList<Value>) value.javaValue();
  // switch (jl.size()) {
  // case 3:
  // ret[0] = valueAsFloat(jl.get(0));
  // ret[1] = valueAsFloat(jl.get(1));
  // ret[2] = valueAsFloat(jl.get(2));
  // break;
  //
  // case 2:
  // ret[0] = valueAsFloat(jl.get(0));
  // ret[1] = valueAsFloat(jl.get(1));
  // ret[2] = 0;
  // break;
  //
  // case 1:
  // ret[0] = valueAsFloat(jl.get(0));
  // ret[1] = fill ? ret[0] : 0;
  // ret[2] = fill ? ret[0] : 0;
  // break;
  //
  // default:
  // throw new ADLException("Collect vector expects a list of length 1, 2 or 3");
  // }
  // } else {
  // ret[0] = valueAsFloat(value);
  // ret[1] = fill ? ret[0] : 0;
  // ret[2] = fill ? ret[0] : 0;
  // }
  //
  // return ret;
  // }
  //
  // private float valueAsFloat(Value value) {
  // if (value instanceof __real64) return (float) value.javaValue();
  // if (value instanceof __int32) {
  // int ret1 = (int) value.javaValue();
  // float ret = ret1;
  // return ret;
  // }
  // throw new ADLException("Expected an __int32 or a __real64; found a " + value.getClass().getSimpleName());
  // }
  //
  // private Value print(PrintStream ps, Value argument) {
  // LinkedList<Value> list = argument instanceof __list ? ((__list) argument).javaValue() : null;
  // if (list == null)
  // ps.print(argument.toValueString());
  // else
  // for (Value v : list)
  // System.out.print(v.toValueString());
  // return iTerms.valueEmpty;
  // }
  // }
  //
}

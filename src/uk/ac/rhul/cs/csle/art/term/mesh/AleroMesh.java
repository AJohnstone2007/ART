package uk.ac.rhul.cs.csle.art.term.mesh;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import javafx.collections.ObservableFloatArray;
import javafx.collections.ObservableIntegerArray;
import javafx.scene.shape.ObservableFaceArray;
import javafx.scene.shape.TriangleMesh;
import uk.ac.rhul.cs.csle.art.fx.Alero;
import uk.ac.rhul.cs.csle.art.term.mesh.csg.CSG;
import uk.ac.rhul.cs.csle.art.term.mesh.csg.Polygon;
import uk.ac.rhul.cs.csle.art.term.mesh.csg.Vertex;

/* Notes on our superclass TriangleMesh
 *
 * The default format for a mesh is VertexFormat.POINT_TEXCOORD which does not use normals.
 *
 * We have an integer array faces which has six integer elements per triangle as p0, t0, p1, t1, p2, t2
 * where the pi are integer indixes into the points array and the ti are indices into the texCoords array
 *
 * We have a float array points in which a coordinate is stored as x, y, z
 *
 */
public class AleroMesh extends TriangleMesh {

  public boolean isLOM = false;

  public AleroMesh() {
  }

  // Normalised AleroMesh from CSG -- redo using sorting and arrays to remove need for hash/equals in subclasses
  public AleroMesh(CSG csg) {
    int faceCount = 0;
    Map<Vertex, Integer> pointMap = new HashMap<>();
    int nextFreePoint = 0;
    for (Polygon p : csg.polygons) // Check if polygon has more than three faces and triangulate!
      for (Vertex v : p.vertices) {
        if (pointMap.get(v) == null) pointMap.put(v, nextFreePoint++);
        faceCount += p.vertices.size() - 2; // Number of triangle needed for this polygon
      }

    ObservableFaceArray faces = getFaces();
    ObservableFloatArray points = getPoints();

    faces.resize(faceCount * 6);
    points.resize(3 * pointMap.keySet().size());

    getTexCoords().resize(2);
    for (int i = 0; i < getTexCoords().size(); i++)
      getTexCoords().set(i, 0f);

    getFaceSmoothingGroups().resize(faceCount);
    for (int i = 0; i < getFaceSmoothingGroups().size(); i++)
      getFaceSmoothingGroups().set(i, 0);

    for (Vertex k : pointMap.keySet()) {
      int pointIndex = pointMap.get(k) * 3;
      points.set(pointIndex, (float) k.pos.x);
      points.set(pointIndex + 1, (float) k.pos.y);
      points.set(pointIndex + 2, (float) k.pos.z);
    }

    int fi = 0;
    for (Polygon p : csg.polygons) // Check if polygon has more than three faces and triangulate!
      for (int i = p.vertices.size() - 1; i > 1; i--) {
        faces.set(fi++, pointMap.get(p.vertices.get(i)));
        faces.set(fi++, 0);
        faces.set(fi++, pointMap.get(p.vertices.get(i - 1)));
        faces.set(fi++, 0);
        faces.set(fi++, pointMap.get(p.vertices.get(0)));
        faces.set(fi++, 0);
      }
  }

  public AleroMesh(String filename) throws Exception {
    this(new File(filename));
  }

  public AleroMesh(File file) throws Exception {
    // First work out if this is an ASCII or a binary STL file
    String intro = "";
    try (FileInputStream fileInputStream = new FileInputStream(file)) {
      int singleCharInt;
      for (int i = 0; i < 5 && ((singleCharInt = fileInputStream.read()) != -1); i++)
        intro += (char) singleCharInt;
    } catch (FileNotFoundException e) {
      throw new Exception(e.getMessage() + " Unable to locate STL file " + file.getPath());
    } catch (IOException e) {
      throw new Exception("I/O exception whilst reading STL file " + file.getPath());
    }

    isASCII = intro.equals("solid");

    if (isASCII)
      try {
        scanner = new Scanner(file);
        scanner.nextLine(); // Skip the "solid... " intro string
        while (scanner.hasNext("facet")) // Read all the facets
          readFacetASCII();
        scanner.next("endsolid");// Skip the outro string
        scanner.close();
      } catch (IOException e) {
        throw new Exception("Format error in ASCII STL file " + e.getMessage());
      }
    else {
      // 1. Load binary STL file into buffer
      long baseTime = System.nanoTime();
      long initTime = baseTime;
      try {
        binarySTLBuffer = Files.readAllBytes(Paths.get(file.getPath()));
      } catch (FileNotFoundException e) {
        throw new Exception("Unable to open binary STL file ");
      } catch (IOException e) {
        throw new Exception("I/O error in binary STL file");
      }
      long intervalTime = System.nanoTime();

      bufferIndex = 80;
      int facetCount = readInt();
      Alero.console("Read binary STL with " + facetCount + " facets in " + String.format("%.3f", (intervalTime - baseTime) * 1E-6) + "ms\n");
      baseTime = System.nanoTime();

      // 2. Scan buffer, loading all points into the points array
      float points[] = new float[facetCount * 9]; // three x,y,z points per triangle
      int pointIndex = 0;
      for (int f = 0; f < facetCount; f++) {
        bufferIndex += 3 * 4; // Skip normal (x,y,z) - three floats, four bytes each
        for (int p = 0; p < 9; p++) // Read three points, each with an x,y,z value
          points[pointIndex++] = readFloat();
        bufferIndex += 2; // skip attributes
      }
      // 2a: Debug - print points array
      // System.out.println("Points before sorting");
      // for (int i = 0; i < points.length; i += 3)
      // System.out.println(i + ": " + points[i] + ", " + points[i + 1] + ", " + points[i + 2]);

      // 3. Quicksort points array
      qsortFloatTriple(points, 0, points.length - 3); // Each point is three floats...

      // 3a: Debug - print points array
      // System.out.println("Points after sorting");
      // for (int i = 0; i < points.length; i += 3)
      // System.out.println(i + ": " + points[i] + ", " + points[i + 1] + ", " + points[i + 2]);

      // 4. Slide down elements over duplicates
      int topPoint = 0; // After sliding, the valid block will be points[0..topPoint]
      for (int i = 0; i < points.length; i += 3) {
        if (compareFloatTriple(points[topPoint], points[topPoint + 1], points[topPoint + 2], points[i], points[i + 1], points[i + 2]) != 0) {
          topPoint += 3;
          points[topPoint] = points[i];
          points[topPoint + 1] = points[i + 1];
          points[topPoint + 2] = points[i + 2];
        }
      }
      topPoint += 3; // Don't forget to include the final one in the valid block
      intervalTime = System.nanoTime();

      // // 4a: Debug - print points array
      // System.out.println("Points after sliding");
      // for (int i = 0; i < topPoint; i += 3)
      // System.out.println(i + ": " + points[i] + ", " + points[i + 1] + ", " + points[i + 2]);

      Alero.console("Points compressed from " + (points.length / 3) + " to " + (topPoint / 3) + " in " + String.format("%.3f", (intervalTime - baseTime) * 1E-6)
          + "ms\n");
      baseTime = System.nanoTime();

      // 5. Rescan buffer loading facet array and edge array
      bufferIndex = 80;
      readInt(); // Skip facet count

      int facets[] = new int[facetCount * 6];
      for (int f = 0; f < facetCount; f++) {
        bufferIndex += 3 * 4; // Skip normal (x,y,z) - three floats, four bytes each
        for (int p = 0; p < 3; p++) {// Read three points, each with an x,y,z value
          float x = readFloat();
          float y = readFloat();
          float z = readFloat();

          int point = binarySearchFloatTriple(points, 0, topPoint, x, y, z);

          // System.out.println("Read point (" + x + ", " + y + ", " + z + ") located at points array position " + point);

          facets[f * 6 + p * 2] = point / 3; // Leaving zeroes for the texture point
          facets[f * 6 + p * 2 + 1] = 0;
        }
        bufferIndex += 2; // skip attributes
      }

      getFaceSmoothingGroups().resize(facetCount);

      intervalTime = System.nanoTime();

      // 5a: Debug - print facets array
      // System.out.println("Facets array");
      // for (int f = 0; f < facetCount; f++)
      // System.out
      // .println(f + ": " + facets[f] + ", " + facets[f + 1] + ", " + facets[f + 2] + ", " + facets[f + 3] + ", " + facets[f + 4] + ", " + facets[f + 5]);

      Alero.console("Facets mapped in " + String.format("%.3f", (intervalTime - baseTime) * 1E-6) + "ms\n");
      baseTime = System.nanoTime();

      getPoints().addAll(points, 0, topPoint);
      getFaces().addAll(facets);

      intervalTime = System.nanoTime();
      Alero.console("Mesh loaded in" + String.format("%.3f", (intervalTime - baseTime) * 1E-6) + "ms\n");

      Alero.console("STL load in" + String.format("%.3f", (intervalTime - initTime) * 1E-6) + "ms\n");
    }

    getTexCoords().resize(2);
    for (int i = 0; i < getTexCoords().size(); i++)
      getTexCoords().set(i, 0f);
  }

  private int binarySearchFloatTriple(float[] points, int low, int high, float keyX, float keyY, float keyZ) {
    int mid;

    while (low <= high) {
      mid = 3 * (low / 3 + ((high / 3 - low / 3) / 2));
      switch (compareFloatTriple(points[mid], points[mid + 1], points[mid + 2], keyX, keyY, keyZ)) {
      case -1:
        low = mid + 3;
        break;
      case +1:
        high = mid - 3;
        break;
      default:
        return mid;
      }
    }
    return -1;
  }

  // Must be called with the first of the begin and end triples, typically - and points.length - 3
  private void qsortFloatTriple(float[] points, int begin, int end) {
    if (begin < end) {
      int partitionIndex = partitionFloatTriple(points, begin, end);
      qsortFloatTriple(points, begin, partitionIndex - 3);
      qsortFloatTriple(points, partitionIndex + 3, end);
    }
  }

  private int partitionFloatTriple(float[] points, int begin, int end) {
    float pivotX = points[end];
    float pivotY = points[end + 1];
    float pivotZ = points[end + 2];

    int i = (begin - 3);

    for (int j = begin; j < end; j += 3) {
      if (compareFloatTriple(points[j], points[j + 1], points[j + 2], pivotX, pivotY, pivotZ) <= 0) {
        i += 3;
        swap(points, j, i);
      }
    }

    i += 3;
    swap(points, i, end);
    return i;
  }

  // compare triples left and right; ordering is x dominates over y over z
  private int compareFloatTriple(float leftX, float leftY, float leftZ, float rightX, float rightY, float rightZ) {
    if (leftX > rightX) return 1;
    if (leftX < rightX) return -1;
    if (leftY > rightY) return 1;
    if (leftY < rightY) return -1;
    if (leftZ > rightZ) return 1;
    if (leftZ < rightZ) return -1;
    return 0;
  }

  // swap the triples at startpositions i and j
  private void swap(float points[], int i, int j) {
    float tmpX = points[i];
    float tmpY = points[i + 1];
    float tmpZ = points[i + 2];

    points[i] = points[j];
    points[i + 1] = points[j + 1];
    points[i + 2] = points[j + 2];

    points[j] = tmpX;
    points[j + 1] = tmpY;
    points[j + 2] = tmpZ;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();

    ObservableFloatArray p = getPoints();
    ObservableIntegerArray f = getFaces();
    sb.append("AleroMesh(" + p.size() + " points, " + f.size() / 6 + " triangles)");
    return sb.toString();
  }

  public String toStringFull() {
    if (isLOM) return toStringLOM();
    StringBuilder sb = new StringBuilder();

    ObservableFloatArray p = getPoints();
    ObservableIntegerArray f = getFaces();
    sb.append("AleroMesh(" + p.size() + " points, " + f.size() / 6 + " triangles\n");
    for (int i = 0; i < p.size(); i += 3)
      sb.append("<" + p.get(i) + "," + p.get(i + 1) + "," + p.get(i + 2) + ">\n");

    for (int i = 0; i < f.size(); i++)
      sb.append((i % 6 == 0 ? "\n" : "") + " " + i + ":" + f.get(i));
    sb.append(")");
    return sb.toString();
  }

  /*
   * File I/O
   *
   * Read ASCII or binary STL file collecting the set of vertices and facets so that we can make minimum size meshes Write an ASCII or binary STL file
   */
  private boolean isASCII;
  private FileOutputStream outputStream;
  private byte[] binarySTLBuffer;
  int bufferIndex;
  private Scanner scanner;
  private Point pointA, pointB, pointC;
  public Map<Point, Point> pointMap = new HashMap<>();
  public Map<Face, Face> faceMap = new HashMap<>();

  private int vertexNumber = 0;

  private Point findVertex(float x, float y, float z) {
    Point point = new Point(x, y, z, vertexNumber);
    Point ret = pointMap.get(point);
    if (ret == null) {
      ret = point;
      pointMap.put(point, point);
      vertexNumber++;
    }
    return ret;
  }

  private Face findFace(Face facet) {
    Face ret = faceMap.get(facet);
    if (ret == null) {
      ret = facet;
      faceMap.put(facet, facet);
    }
    return ret;
  }

  private void readFacetASCII() {
    scanner.next("facet");
    scanner.next("normal");
    scanner.nextFloat();
    scanner.nextFloat();
    scanner.nextFloat(); // Normal - discard
    scanner.next("outer");
    scanner.next("loop");

    scanner.next("vertex");
    pointA = findVertex(scanner.nextFloat(), scanner.nextFloat(), scanner.nextFloat());
    scanner.next("vertex");
    pointB = findVertex(scanner.nextFloat(), scanner.nextFloat(), scanner.nextFloat());
    scanner.next("vertex");
    pointC = findVertex(scanner.nextFloat(), scanner.nextFloat(), scanner.nextFloat());

    scanner.next("endloop");
    scanner.next("endfacet");
    findFace(new Face(pointA.number, pointB.number, pointC.number));
  }

  private void readFacetBinary() throws IOException {
    readFloat();
    readFloat();
    readFloat(); // Normal - discard

    pointA = findVertex(readFloat(), readFloat(), readFloat());
    pointB = findVertex(readFloat(), readFloat(), readFloat());
    pointC = findVertex(readFloat(), readFloat(), readFloat());
    // Util.debug("Read binary facet " + pointA + "; " + pointB + "; " + pointC);
    bufferIndex += 2; // skip attributes
    findFace(new Face(pointA.number, pointB.number, pointC.number));
  }

  private float readFloat() throws IOException {
    return Float.intBitsToFloat(readInt());
  }

  private int readInt() throws IOException {
    // Note - Java guarantees left to right ordering: do not try this in C. We need 0xFF because of sign extension
    return (0xFF & binarySTLBuffer[bufferIndex++]) | (0xFF & binarySTLBuffer[bufferIndex++]) << 8 | (0xFF & binarySTLBuffer[bufferIndex++]) << 16
        | (0xFF & binarySTLBuffer[bufferIndex++]) << 24;
  }

  public void toASCIIFile(String filename) throws FileNotFoundException {
    toASCIIFile(new File(filename));
  }

  public void toASCIIFile(File file) throws FileNotFoundException {
    ObservableFaceArray f = getFaces();
    ObservableFloatArray p = getPoints();
    PrintStream ps = new PrintStream(file);

    ps.println("solid Alero output"); // Intro string
    for (int fi = 0; fi < f.size(); fi += 6) { // Each trianglar has three vertices interleaved with texture coords
      ps.print("facet normal 0 0 0\nouter loop");
      for (int v = 0; v < 6; v += 2) {
        ps.print("\nvertex");
        int base = f.get(fi + v) * 3;
        ps.print(" " + p.get(base) + " " + p.get(base + 1) + " " + p.get(base + 2));
      }
      ps.println("\nendloop\nendfacet");
    }
    ps.println("endsolid"); // Outro string
    ps.close();
  }

  public void toBinaryFile(String filename) throws IOException {
    toBinaryFile(new File(filename));
  }

  public void toBinaryFile(File file) throws IOException { // This can be speeded up - use buffered output stream and writeFloatBuffer
    ObservableFaceArray f = getFaces();
    ObservableFloatArray p = getPoints();
    outputStream = new FileOutputStream(file);

    for (int i = 0; i < 80; i++) // Write empty header of 80 bytes
      writeByte(0x23);
    writeInteger(f.size() / 6); // Six integers per triangle comprising p0, t0, p1, t1, p2, t2
    for (int fi = 0; fi < f.size(); fi += 6) { // Each trianglar has three vertices interleaved with texture coords
      writeFloat(0); // Normal - unused
      writeFloat(0);
      writeFloat(0);
      for (int v = 0; v < 6; v += 2) {
        int base = f.get(fi + v) * 3;
        writeFloat(p.get(base));
        writeFloat(p.get(base + 1));
        writeFloat(p.get(base + 2));
      }
      writeByte(0); // Unused attributes
      writeByte(0);
    }
    outputStream.close();
  }

  private void writeFloat(float f) throws IOException { // Little endian float output as bytes
    writeInteger(Float.floatToRawIntBits(f));
  }

  private void writeInteger(int i) throws IOException { // Little endian integer output
    outputStream.write(0xFF & i);
    outputStream.write(0xFF & (i >>> 8));
    outputStream.write(0xFF & (i >>> 16));
    outputStream.write(0xFF & (i >>> 24));
  }

  private void writeByte(int i) throws IOException {
    outputStream.write(i);
  }

  /***
   * Analysis routines **
   *
   * Thoughts on analyses
   *
   * We already have an array of vertices that are sorted by x,y,z coordinates
   *
   * Each triangle has three vertices and three edges: triangle a,b,c has edges ab, bc and ca
   *
   * We can make a map from edges (vertex pairs) to faces. Each edge should be in exactly two faces. Where an edge is in other numbers of faces, turn those
   * faces red.
   *
   * Simplify3D identifies orphaned faces, duplicate facesand holes. It also flips triangles as necessary.
   *
   * Self intersections
   *
   * Very narrow triangles
   *
   * A complex vertex is one neigbours do not form a disk
   *
   * A complex edge is one with more than two faces
   *
   *
   */

  public void analyse() {
    analyseCloseVertices();
    analyseEdges();
    analyseWindingOrders();
  }

  public Set<Point> analyseCloseVertices() {
    System.out.println("STL close vertex analyser report");
    System.out.println(faceMap.keySet().size() + " facets using " + pointMap.keySet().size() + " unique vertices");
    Set<Point> ret = new HashSet<>();
    /* make an array of the vertices and sort it by x then y then z to allow fast location of nearby vertices */
    Point[] verticesArray = new Point[pointMap.keySet().size()];

    int i = 0;
    for (Point v : pointMap.keySet())
      verticesArray[i++] = v;
    Arrays.sort(verticesArray);

    double snap = 0.001;

    for (i = 1; i < verticesArray.length; i++)
      if (delta(verticesArray[i].x, verticesArray[i - 1].x) <= snap && delta(verticesArray[i].y, verticesArray[i - 1].y) <= snap
          && delta(verticesArray[i].z, verticesArray[i - 1].z) <= snap) {
        System.out.println("Close vertices " + verticesArray[i - 1] + " " + verticesArray[i]);

        ret.add(verticesArray[i]);
        ret.add(verticesArray[i - 1]);
      }

    return ret;
  }

  static double delta(double l, double r) {
    if (l > r)
      return l - r;
    else
      return r - l;
  }

  private void analyseWindingOrders() {
    // TODO Auto-generated method stub

  }

  private void analyseEdges() {
    // TODO Auto-generated method stub

  }

  /***
   * Transformations hard wired into the points array - these are slow, but allow me to develop my understanding
   *
   * @return
   ***/
  public AleroMesh scale(float scaleX, float scaleY, float scaleZ) {
    ObservableFloatArray p = getPoints();
    for (int i = 0; i < p.size(); i += 3) {
      p.set(i, p.get(i) * scaleX);
      p.set(i + 1, p.get(i + 1) * scaleY);
      p.set(i + 2, p.get(i + 2) * scaleZ);
    }
    return this;
  }

  public AleroMesh translate(float offsetX, float offsetY, float offsetZ) {
    ObservableFloatArray p = getPoints();
    for (int i = 0; i < p.size(); i += 3) {
      p.set(i, p.get(i) + offsetX);
      p.set(i + 1, p.get(i + 1) + offsetY);
      p.set(i + 2, p.get(i + 2) + offsetZ);
    }
    return this;
  }

  //@formatter:off
  /*
   * Rotation matrices for cardinal axes R_x(T)
   *
   * R_x:
   *  1     0     0
   *  0     cosT  sinT
   *  0    -sinT  cosT
   *
   * R_y:
   *  cosT 0     -sinT
   *  0    1      0
   *  sinT 0      cosT
   *
   * R_z:
   *  cosT  sinT  0
   * -sinT  cosT  0
   *  0     0     1
   *
   */
  //@formatter:on
  public AleroMesh rotateX(float theta) { // rotate around the X axis. When looking from the origin towards X+, positive angle implies clockwise rotation
    if (theta == 0) return this;
    ObservableFloatArray p = getPoints();
    double thetaR = Math.toRadians(theta);
    float cosTheta = (float) Math.cos(thetaR);
    float sinTheta = (float) Math.sin(thetaR);
    for (int i = 0; i < p.size(); i += 3) {
      int yi = i + 1;
      float y = p.get(yi);
      int zi = i + 2;
      float z = p.get(zi);
      // x point unchanged
      p.set(yi, y * cosTheta - z * sinTheta); // y point
      p.set(zi, y * sinTheta + z * cosTheta); // z point
    }
    return this;
  }

  public AleroMesh rotateY(float theta) { // rotate around the Y axis. When looking from the origin towards Y+, positive angle implies clockwise rotation
    if (theta == 0) return this;
    ObservableFloatArray p = getPoints();
    double thetaR = Math.toRadians(theta);
    float cosTheta = (float) Math.cos(thetaR);
    float sinTheta = (float) Math.sin(thetaR);
    for (int i = 0; i < p.size(); i += 3) {
      float x = p.get(i);
      int zi = i + 2;
      float z = p.get(zi);
      p.set(i, x * cosTheta + z * sinTheta); // x point
      // y point unchanged
      p.set(zi, x * -sinTheta + z * cosTheta); // z point
    }
    return this;
  }

  public AleroMesh rotateZ(float theta) { // rotate around the Z axis. When looking from the origin towards Z+, positive angle implies clockwise rotation
    if (theta == 0) return this;
    ObservableFloatArray p = getPoints();
    double thetaR = Math.toRadians(theta);
    float cosTheta = (float) Math.cos(thetaR);
    float sinTheta = (float) Math.sin(thetaR);
    for (int i = 0; i < p.size(); i += 3) {
      float x = p.get(i);
      int yi = i + 1;
      float y = p.get(yi);
      p.set(i, x * cosTheta - y * sinTheta); // x point
      p.set(yi, x * sinTheta + y * cosTheta); // y point
      // z point unchanged
    }
    return this;
  }

  public float minX = Float.MAX_VALUE;
  public float minY = Float.MAX_VALUE;
  public float minZ = Float.MAX_VALUE;

  public float maxX = Float.MIN_VALUE;
  public float maxY = Float.MIN_VALUE;
  public float maxZ = Float.MIN_VALUE;

  public void computeBoundingBox() {
    minX = Float.MAX_VALUE;
    minY = Float.MAX_VALUE;
    minZ = Float.MAX_VALUE;

    maxX = Float.MIN_VALUE;
    maxY = Float.MIN_VALUE;
    maxZ = Float.MIN_VALUE;

    ObservableFloatArray p = getPoints();
    for (int i = 0; i < p.size(); i += 3) {
      float x = p.get(i);
      float y = p.get(i + 1);
      float z = p.get(i + 2);

      if (x < minX) minX = x;
      if (y < minY) minY = y;
      if (z < minZ) minZ = z;

      if (x > maxX) maxX = x;
      if (y > maxY) maxY = y;
      if (z > maxZ) maxZ = z;
    }
  }

  public void centreBoundingBox() {
    computeBoundingBox();
    translate(-(minX + (maxX - minX) / 2), -(minY + (maxY - minY) / 2), -(minZ + (maxZ - minZ) / 2));
  }

  public Double volume() {
    return ((double) maxX - (double) minX) * ((double) maxY - (double) minY) * ((double) maxZ - (double) minZ);
  }

  class Point implements Comparable<Object> {
    public float x;
    public float y;
    public float z;
    public int number;

    Point(float x, float y, float z, int number) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.number = number;
    }

    @Override
    public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + Float.floatToIntBits(x);
      result = prime * result + Float.floatToIntBits(y);
      result = prime * result + Float.floatToIntBits(z);
      return result;
    }

    @Override
    public boolean equals(Object obj) {
      if (this == obj) return true;
      if (obj == null) return false;
      if (getClass() != obj.getClass()) return false;
      Point other = (Point) obj;
      if (Float.floatToIntBits(x) != Float.floatToIntBits(other.x)) return false;
      if (Float.floatToIntBits(y) != Float.floatToIntBits(other.y)) return false;
      if (Float.floatToIntBits(z) != Float.floatToIntBits(other.z)) return false;
      return true;
    }

    @Override
    public String toString() {
      return (number + ":(" + x + "," + y + "," + z + ")");
    }

    @Override
    public int compareTo(Object o) {
      Point other = (Point) o;

      if (x < other.x) return -1;
      if (x > other.x) return 1;

      if (y < other.y) return -1;
      if (y > other.y) return 1;

      if (z < other.z) return -1;
      if (z > other.z) return 1;

      return 0;
    }
  }

  public class Face {
    final int a, b, c;

    Face(int a, int b, int c) {
      this.a = a;
      this.b = b;
      this.c = c;
    }

    @Override
    public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + a;
      result = prime * result + b;
      result = prime * result + c;
      return result;
    }

    @Override
    public boolean equals(Object obj) {
      if (this == obj) return true;
      if (obj == null) return false;
      if (getClass() != obj.getClass()) return false;
      Face other = (Face) obj;
      if (a != other.a) return false;
      if (b != other.b) return false;
      if (c != other.c) return false;
      return true;
    }

    @Override
    public String toString() {
      return "<" + a + "," + b + "," + c + ">";
    }
  }

  /* LOM stuff below this line */
  /*
   * A LOM is a standard mesh, but organised so that we can easily locate connected triangles
   *
   * The core idea is that a LOM comprises a sequence of rings of points. Each ring is called a layer, and the layers are arranged within the mesh points array
   * in order.
   *
   * Each LOM can also have a generating expression which specifies whether the transition between layers is governed by linear, circular or bezier transforms,
   * with or without rotations.
   *
   * A LOM without a generating expression is called a low-level LOM or LLOM
   *
   * The intention is that LOMs and LLOMs may be manipulated under mouse control
   *
   */

  int ringVertexCount, extrusionVertexCount;

  // Generate mesh from basePath extruded through extrusionPath with scaleFactors applied: no other transform allowed
  public AleroMesh(float[] basePath, float[] extrusionPath) throws Exception {
    isLOM = true;
    ringVertexCount = basePath.length / 3;
    extrusionVertexCount = extrusionPath.length / 3;

    int meshVertexCount = ringVertexCount * (1 + extrusionVertexCount);
    int meshFacetCount = 2 * ringVertexCount * extrusionVertexCount // layer facets
        + 2 * (ringVertexCount - 2); // base and top facets

    // 1: parameter consistency checking
    if (basePath.length < 3) throw new Exception("LayeredOrderedMesh: basePath array size must be at least three");
    if (basePath.length % 3 != 0) throw new Exception("LayeredOrderedMesh: basePath array size " + basePath.length + " is not a multiple of three");
    if (extrusionPath.length % 3 != 0)
      throw new Exception("LayeredOrderedMesh: extrusionPath array size " + extrusionPath.length + " is not a multiple of three");

    getTexCoords().addAll(0, 1, // 0
        1, 1, // 1
        1, 0, // 2
        0, 0); // 3

    // Load points array
    ObservableFloatArray points = getPoints();
    points.resize(3 * meshVertexCount);
    int pi = 0; // running index into the points array

    for (int p = 0; p < basePath.length; p++) // Load base points
      points.set(pi++, basePath[p]);

    for (int l = 0; l < extrusionVertexCount; l++) // Load rigCount layers of extruded points
      for (int p = 0; p < ringVertexCount; p++) {
        points.set(pi, points.get(pi - basePath.length) + extrusionPath[l * 3]); // x
        pi++;
        points.set(pi, points.get(pi - basePath.length) + extrusionPath[l * 3 + 1]); // y
        pi++;
        points.set(pi, points.get(pi - basePath.length) + extrusionPath[l * 3 + 2]); // z
        pi++;
      }

    // Load facets array: note that the outside is defined by counterclockwise coordinates as you are looking at the face
    ObservableFaceArray faces = getFaces();
    faces.resize(6 * meshFacetCount); // Each facet needs 6 integers; 3 space coordinates and 3 texture coordinates

    int fi = 0; // running index into the faces array
    for (int l = 0; l < extrusionVertexCount; l++) { // Side faces
      for (int p = 0; p < ringVertexCount; p++) {
        faces.set(fi++, (ringVertexCount * l) + p);
        faces.set(fi++, 0);
        faces.set(fi++, (ringVertexCount * l) + (p + 1) % ringVertexCount); // *
        faces.set(fi++, 1);
        faces.set(fi++, (ringVertexCount * (l + 1)) + p);
        faces.set(fi++, 3);

        faces.set(fi++, (ringVertexCount * l) + (p + 1) % ringVertexCount); // *
        faces.set(fi++, 1);
        faces.set(fi++, (ringVertexCount * (l + 1)) + (p + 1) % ringVertexCount); // *
        faces.set(fi++, 2);
        faces.set(fi++, (ringVertexCount * (l + 1)) + p);
        faces.set(fi++, 3);
      }
    }

    for (int p = 2; p < ringVertexCount; p++) { // bottom faces
      faces.set(fi++, p);
      faces.set(fi++, 0);
      faces.set(fi++, p - 1);
      faces.set(fi++, 2);
      faces.set(fi++, 0);
      faces.set(fi++, 3);
    }

    for (int p = meshVertexCount - 3; p >= meshVertexCount - ringVertexCount; p--) { // top faces
      faces.set(fi++, p);
      faces.set(fi++, 0);
      faces.set(fi++, p + 1);
      faces.set(fi++, 2);
      faces.set(fi++, meshVertexCount - 1);
      faces.set(fi++, 3);
    }
  }

  public String toStringLOM() {
    StringBuilder sb = new StringBuilder();
    sb.append("LOM with " + ringVertexCount + " ring vertices, " + extrusionVertexCount + " extrusion path "
        + (extrusionVertexCount == 1 ? "vertex" : "vertices") + "\n");
    sb.append("Points array\n" + getPoints() + "\nFace array\n" + getFaces());
    for (int i = 0; i < getPoints().size(); i++) {
      if (i % (3 * ringVertexCount) == 0) sb.append("\nPoint ring " + i / (3 * ringVertexCount));
      if (i % 3 == 0) sb.append("\nP" + i / 3);
      sb.append(" " + getPoints().get(i));
    }
    int i;
    for (i = 0; i < 6 * ringVertexCount * (extrusionVertexCount + 1); i += 2) {
      if (i % (ringVertexCount * 12) == 0) sb.append("\nFace ring " + i / (ringVertexCount * 12));
      if (i % 6 == 0) sb.append("\nF" + i / 6);
      sb.append(" " + getFaces().get(i) + ":" + pointToString(getFaces().get(i) * 3) + "(T" + getFaces().get(i + 1) + ":"
          + textureToString(getFaces().get(i + 1) * 2) + ")");
    }

    int startAt = i;
    sb.append("\nInitial");
    for (; i < startAt + 6 * (ringVertexCount - 2); i += 2) {
      if (i % 6 == 0) sb.append("\nF" + i / 6);
      sb.append(" " + getFaces().get(i) + ":" + pointToString(getFaces().get(i) * 3) + "(T" + getFaces().get(i + 1) + ":"
          + textureToString(getFaces().get(i + 1) * 2) + ")");
    }
    startAt = i;
    sb.append("\nFinal");
    for (; i < startAt + 6 * (ringVertexCount - 2); i += 2) {
      if (i % 6 == 0) sb.append("\nF" + i / 6);
      sb.append(" " + getFaces().get(i) + ":" + pointToString(getFaces().get(i) * 3) + "(T" + getFaces().get(i + 1) + ":"
          + textureToString(getFaces().get(i + 1) * 2) + ")");
    }
    sb.append("\n");

    return sb.toString();
  }

  private String textureToString(int i) {
    return "[" + getTexCoords().get(i) + "," + getTexCoords().get(i + 1) + "]";
  }

  private String pointToString(int i) {
    return "[" + getPoints().get(i) + "," + getPoints().get(i + 1) + "," + getPoints().get(i + 2) + "]";
  }

}

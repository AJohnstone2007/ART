package uk.ac.rhul.cs.csle.art.util;
public class Version {
  public static int major() {return 5;}
  public static int minor() {return 0;}
  public static int build() {return 1068;}
  public static String timeStamp() {return "2026-12-28 22:58:45";}
  public static String version() { return major()+"_"+minor()+"_"+build() + " " + timeStamp(); };
}

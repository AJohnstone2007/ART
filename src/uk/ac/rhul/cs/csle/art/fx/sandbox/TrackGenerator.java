package uk.ac.rhul.cs.csle.art.fx.sandbox;

public class TrackGenerator {

  /*********************************************************************************
   *
   * ATG - November 2026
   *
   * Adrian's Track Generator V2.0
   *
   * Track is specified as a sequence of circular segments specified by radius and angle, optionally preceded by a sleeper
   *
   * Connectors are special sleepers, split with pegs
   *
   * Predefined centreline radii in mm: R1=550, R2=700, R3=850, R4=1000
   *
   * Predined extent radii with Marklin 80mm sleepers in mm: R1=590, R2=740, R3=890, R4=1040
   *
   * Predined extent diameter with Marklin 80mm sleepers in mm: R1=1180, R2=1480, R3=1780, R4=2080
   *
   * UK standard trestle table is 6' by 2'6" or 1828.8mm by 762mm - three side by side is 1828.8 by 2286
   *
   * IKEA table tops are 600mm by 1000mm or 1200mm or 1400mm 2000mm - six 600x1200 arranged as 3x2 is 1800x2400
   *
   * An R1 circle fits on two 120x60cm tables
   *
   * The 15cm radius separation allows clearance for overhangs on J69, J94, Terrier and Tenmille or GER 4-wheel coaches
   *
   * Sleeper angles in degrees to generate approximately correct sleeper spacings: R1=2.5, R2=2, R3=1.666. (1 2/3) R4 = 1.5
   *
   * A Qidi Plus 4 build plate can just accomodate 3 R1/30 pieces using void R1_30x3 which has carefully designed rotate and translate elements
   *
   *********************************************************************************/
  double R1 = 550, R2 = 700, R3 = 850, R4 = 1000;
  double R1angle = 2.5, R2angle = 2, R3angle = 5 / 3, R4angle = 1.5;
  double nominalGauge = 45;
  double sleeperX = 80, sleeperY = 8.5, sleeperZ = 4;
  double strutX = 2, strutZ = 2;
  double chairBaseX = 12.5, chairBaseY = 5, chairBaseZ = 0.5, chairJawX = 8, chairJawY = 2.4, chairJawZ = 2.4, chairNutZ = 1;
  double railHeadX = 2.5, railHeadZ = 1.6, railFootX = 4.5, railFootZ = 1.2, railWebX = 1.5, railWebZ = 2.1;
  double railZ = railHeadZ + railWebZ + railFootZ;

  /***
   * // 4. Gauge 3 track for multigauge display - 2 1/2" is 10 x 1/4"; G1 is 7 x 1/4" hence scale factor is 10/7 = 1.428 G1G3factor = 1.428; nominalGauge =
   * 2.5*25.4;
   *
   * sleeperX = 80 * G1G3factor; sleeperY = 8.5 * G1G3factor; sleeperZ = 4; sleeperGapY = 12 ; sleeperSpacing = sleeperY + sleeperGapY; sleeperWallThickness =
   * 1.5;
   *
   * defaultStrut = true; strutX = 2; strutZ = 2;
   *
   * chairBaseX = 12.5 * G1G3factor; chairBaseY = 5 * G1G3factor; chairBaseZ = 0.5; chairJawX = 8 * G1G3factor; chairJawY = 2.4 * G1G3factor; chairJawZ = 2.4;
   * chairNutZ = 1 * G1G3factor;
   *
   * railHeadX = 3; railHeadZ = 1.6 * G1G3factor; railFootX = 4.5 * G1G3factor; railFootZ = 1.2 * G1G3factor; railWebX = 1.5 * G1G3factor; railWebZ = 2.1 *
   * G1G3factor;
   *
   */

  double connectorBumpR = 1, connectorBumpSeparation = 10, connectorPinX = 14, connectorPinBaseY = 1, connectorPinY = 2.5, connectorPinZ = sleeperZ - 1,
      connectorPinWaistZ = 1, connectorClearance = 0.15, connectorPinClearance = 0.3, connectorPinOffsetY = 0.2;
  double connectorRailFragment = 2; // length of rail in chair of sleeper
  double connectorChamferAngle = 0;
  double gauge = nominalGauge + railHeadX;
  double defaultCant = 2.86; // 1:20 is 2.86 degrees

}
// void pin(double clearance) {
// pinY=connectorPinY+clearance;pinBaseY=connectorPinBaseY+clearance;pinX=connectorPinX;pinZ=connectorPinZ+clearance;pinWaistZ=connectorPinWaistZ;
//
// rotate([90,0,90])translate([0,0,-pinX/2])linear_extrude(pinX)polygon([ // polygons are laid out in XY and extuded in Z, so we need to permute coordinate.
// // Sleeper is length across X, so Z->x
// [-pinY/2,pinZ],[-pinY/2,pinWaistZ],[-pinBaseY/2,0],[+pinBaseY/2,0],[+pinY/2,pinWaistZ],[+pinY/2,pinZ],]);
// }
//
// /* Rail profiles *******************************************************************************/
// // Rail profiles are polygons in the XY plane which is required for rotate_extrude: points start at lower left and go clockwise
// void simpleRailProfile() {
// polygon([[-railFootX/2,-railZ/2],[-railFootX/2,-railZ/2+railFootZ],[-railWebX/2,-railZ/2+railFootZ],[-railWebX/2,+railZ/2-railHeadZ],[-railHeadX/2,+railZ/2-railHeadZ],[-railHeadX/2,+railZ/2],[+railHeadX/2,+railZ/2],[+railHeadX/2,+railZ/2-railHeadZ],[+railWebX/2,+railZ/2-railHeadZ],[+railWebX/2,-railZ/2+railFootZ],[+railFootX/2,-railZ/2+railFootZ],[+railFootX/2,-railZ/2]]);
// }
//
// // From page 25 of British Railway Track, second edition 1956
// void BritishStandardNo9_BullheadRailProfile(double A, double B, double C, double D, double E, double F, double G) {
// translate([])circle(radius=F);
// }
//
// void BS95R_1935() {
// BritishStandardNo9_BullheadRailProfile(i(5 + 23 / 32), i(2 + 3 / 4), i(3 / 4), i(1 + 15 / 16), i(1 + 5 / 16), i(1 / 2), i(1 / 4));
// }
//
// void railProfile(double cant) {
// translate([0,railZ/2+sleeperZ+chairBaseZ,0])rotate([0,0,cant])simpleRailProfile();
// }
//
// /* Marklin chair ***************************************************************************/
//
// void chair() {
// color("chocolate")translate([0,0,sleeperZ+chairBaseZ/2])cube([chairBaseX,chairBaseY,chairBaseZ],center=true);color("black")translate([0,0,sleeperZ+chairBaseZ+chairJawZ/2-0.1])cube([chairJawX,chairJawY,chairJawZ],center=true);color("white")translate([-0.3*chairJawX,0,sleeperZ+chairBaseZ+chairJawZ/2+1])cylinder(h=1,d=1.3,center=true,$fn=6);color("white")translate([+0.3*chairJawX,0,sleeperZ+chairBaseZ+chairJawZ/2+1])cylinder(h=1,d=1.3,center=true,$fn=6);color("grey")translate([+0.45*chairBaseX,+0.35*chairBaseY,sleeperZ+chairBaseZ])cylinder(h=1,d=1,center=true,$fn=6);color("grey")translate([+0.45*chairBaseX,-0.35*chairBaseY,sleeperZ+chairBaseZ])cylinder(h=1,d=1,center=true,$fn=6);color("grey")translate([-0.45*chairBaseX,+0.35*chairBaseY,sleeperZ+chairBaseZ])cylinder(h=1,d=1,center=true,$fn=6);color("grey")translate([-0.45*chairBaseX,-0.35*chairBaseY,sleeperZ+chairBaseZ])cylinder(h=1,d=1,center=true,$fn=6);
// }
//
// void strutProfile() {
// translate([0,strutZ/2,0])polygon([[-strutX/2,-strutZ/2],[-strutX/2,+strutZ/2],[+strutX/2,+strutZ/2],[+strutX/2,-strutZ/2]]);
// }
//
// void sleeperCore(boolean flip) { // flip is used for asymmetric sleepers, such as multi-gauge
// color("SaddleBrown")translate([0,0,sleeperZ/2])cube([sleeperX,sleeperY,sleeperZ],center=true);translate([+gauge/2,0,0])chair();translate([-gauge/2,0,0])chair();
//
// // Comment out these lines unless you want G2 and G3 rails as well!
// /*
// * G3Gauge = 2.5*25.4; G2Gauge = 2*25.4+railHeadX/2; G1Gauge = 1.75 * 25.4 +railHeadX/2;
// *
// * if (flip) {color("red") translate([-(G1Gauge - G3Gauge/2), 0, 0]) chair(); color("green") translate([-(G2Gauge - G3Gauge/+2), 0, 0]) chair(); } else
// * {color("red") translate([G1Gauge - G3Gauge/2, 0, 0]) chair(); color("green") translate([G2Gauge - G3Gauge/+2, 0, 0]) chair(); }
// */
// }
//
// void sleeper() {
// sleeperCore(false);
// }
//
// void connectorLengthMask() { // Factored out so that pathElement can cut the rails to match
// translate([sleeperX/2-gauge/2-chairJawX/2-connectorClearance,sleeperX/2-connectorClearance,0])rotate([connectorChamferAngle,0,0])cube([sleeperX,sleeperX,100],center=true);
// }
//
// void connectorCore(boolean flip){
// pinOffsetY = connectorPinY/2 + connectorPinOffsetY;
//
// difference() {
// sleeperCore(flip);
// // Cut along length of sleeper
// connectorLengthMask();
// // Cut out pin slot
// translate([-gauge/2 - chairJawX/2 - 1, pinOffsetY, 0]) pin(connectorPinClearance);
// // Cut off end of sleeper
// translate([sleeperX/2 + gauge/2 + chairJawX/2 - 1*connectorClearance , -sleeperX/2+connectorClearance, 0]) cube([sleeperX, sleeperX, 100], center = true);
// // Cut out detent
// translate([-connectorBumpSeparation/2, -connectorClearance, (sleeperZ-1)/2-0.1]) cylinder(sleeperZ-1, r = connectorBumpR + connectorClearance, center = true,
// $fn=180);
// }
//
// difference(){
// // Add pin
// translate([gauge/2 + chairJawX/2, -pinOffsetY, 0]) pin(0);
// // Cut chamfer on pin
// translate([gauge/2 + chairJawX/2 + connectorPinX/2 - 1, -sleeperY/4, sleeperZ/2]) rotate([0,0,-45]) cube([2.5,5,10], center=true);
// }
//
// // Add detent bump
// translate([+connectorBumpSeparation/2, -connectorClearance, (sleeperZ-1)/2-0.1]) cylinder(sleeperZ-1, r = connectorBumpR, center = true, $fn=180);
// }
//
// void connector() {
// connectorCore(false);
// }
//
// /* Rail extrusions ****************************************************************************/
//
// // Make a rail in the XY-plane down the Y-positive axis from the origin, raised by railOffsetZ
// // If angle is zero, then a straight rail of length radius mm (mathematically odd special case - the natural length would be zero)
// // If angle is positive, then curve towards Y+ over angle segmentAngle
// // If angle is negative, them curve towards Y- over angle segmentAngle
// void railExtrusionByRadiusAngle(double radius, double thisAngle, boolean cant, boolean strut) {
// color("silver")if(thisAngle==0)rotate([90,0,180])linear_extrude(radius){railProfile(cant);if(strut)strutProfile();} // Special case: straight rail
// else rotate([0,0,180])translate([radius,0,0])rotate_extrude(angle=thisAngle)translate([-radius,0,0]){railProfile(cant);if(strut)strutProfile();}
// }
//
// void railExtrusionByRadiusLength(double radius, double length, boolean cant, boolean strut) {
// railExtrusionByRadiusAngle(radius, radius == 0 ? length : 360 * length / (2 * PI * radius), cant, strut);
// }
//
// void railExtrusionByLengthAngle(double length, double angle, boolean cant, boolean strut) {
// railExtrusionByRadiusAngle(angle == 0 ? length : (360 * length / (2 * PI * (angle < 0 ? -angle : angle))), angle, cant, strut);
// }
//
// void railsByRadiusAngle(double radius, double angle, boolean cant, boolean strut) {
// sign=angle<0?-1:1;offset=(angle==0?0:gauge/2);translate([sign*(+gauge/2),0,0])railExtrusionByRadiusAngle(radius+offset,angle,-cant,strut);translate([sign*(-gauge/2),0,0])railExtrusionByRadiusAngle(radius-offset,angle,cant,strut);
//
// // Comment out these lines unless you want G2 and G3 rails as well!
// /*
// * G3Gauge = 2.5*25.4; G2Gauge = 2*25.4+railHeadX/2; G1Gauge = 1.75 * 25.4 +railHeadX/2;
// *
// * color("red") translate([sign * G1Gauge - G3Gauge/2, 0, 0]) railExtrusionByRadiusAngle(radius+offset, angle, -cant, false); color("green") translate([sign
// * * G2Gauge - G3Gauge/+2, 0, 0]) railExtrusionByRadiusAngle(radius+offset, angle, -cant, false);
// */
// }
//
// void railsByRadiusLength(double radius, double length, boolean cant, boolean strut) {
// offset=gauge/2;radiusOffset=length==0?0:length<0?-offset:offset;angle=360*length/(2*PI*radius);lengthOffset=length==0?0:radiusOffset*angle/360*2*PI;translate([0,-offset,0])railExtrusionByRadiusLength(radius+radiusOffset,length+lengthOffset,-cant,strut);translate([0,+offset,0])railExtrusionByRadiusLength(radius-radiusOffset,length-lengthOffset,cant,strut);
// }
//
// void railsByLengthAngle(double length, double angle, booelean cant, boolean strut) {
// offset=gauge/2;lengthOffset=angle==0?0:offset*angle/360*2*PI;translate([0,-offset,0])railExtrusionByLengthAngle(length+lengthOffset,angle,-cant,strut);translate([0,+offset,0])railExtrusionByLengthAngle(length-lengthOffset,angle,cant,strut);
// }
//
// /***********************************************************************************************
// *
// * Functions for computing a revised position from a current position, heading, radius and angle
// *
// * note: an angle of zero degrees means the y-positive direction, which is compass east, and increasing theta rotates anticlockwise navigation uses compass
// * north as zero degrees, and increasing heading rotates clockwise
// *
// ************************************************************************************************/
// // sin(0) = 0; cos(0) = 1
// double polarToCartesianX(double r, double theta) {
// return r * Math.sin(Math.toRadians(theta));
// }
//
// double polarToCartesianY(double r, double theta) {
// return r * Math.cos(Math.toRadians(theta));
// }
//
// double xDelta(double x, double y, double heading, double r, double theta) {
// return (theta == 0 ? (x + polarToCartesianX(r, heading)) : (polarToCartesianY(r, theta + heading) - r));
// }
//
// double yDelta(double x, double y, double heading, double r, double theta) {
// return (theta == 0 ? (y + polarToCartesianY(r, heading)) : polarToCartesianX(r, theta + heading));
// }
//
// enum sleeperKind {
// SLEEPER, CONNECTOR, CONNECTOR180, NOSLEEPER, STRING1, STRING2
// }
//
// /*
// * void pathElement(x, y, heading, points, string1="", string2="xxx") { r = points[0][0]; theta = points[0][1]; railChamfer = (points[0][2] == CONNECTOR) ?
// * connectorChamferAngle: (points[0][2] == CONNECTOR180) ? -connectorChamferAngle : 0;
// *
// * translate([x,y,0]) rotate([0,0,heading]) { if (len(points[0]) == 3){ if (points[0][2] == SLEEPER) sleeper(); else if (points[0][2] == CONNECTOR)
// * connector(); else if (points[0][2] == CONNECTOR180) rotate([0,0,180]) connectorCore(true); else if (points[0][2] == NOSLEEPER); else if (points[0][2] ==
// * STRING1)
// *
// * difference() { sleeper(); translate([0,0,1.99]) rotate([180,0,0]) linear_extrude(2) text(string1, 4, halign="center", valign="center");}else
// * if(points[0][2]==STRING2)
// *
// * difference() { sleeper(); translate([0,0,1.99]) rotate([180,0,0]) linear_extrude(2) text(string2, 4, halign="center", valign="center");}
// *
// * }else sleeper();}
// *
// * translate([x,y,0])rotate([0,0,heading])
// *
// * difference() { railsByRadiusAngle(r, theta); // #connectorLengthMask(); }
// *
// * if(!is_undef(points[1])) // bottom out recursion pathElement(xDelta(x, y, heading, r, theta), yDelta(x, y, heading, r, theta), heading + theta,
// * tail(points), string1, string2); }
// */
//
// void testExtrusions() {
// translate([0,-500,0])color("blue")cube([500,1000,2]);offset=gauge/2;
//
// translate([0,-offset,0])railExtrusionByRadiusAngle(500+offset,90);translate([0,+offset,0])railExtrusionByRadiusAngle(500-offset,90);translate([0,-offset,0])railExtrusionByRadiusAngle(500,0);translate([0,+offset,0])railExtrusionByRadiusAngle(500,0);translate([0,-offset,0])railExtrusionByRadiusAngle(500-offset,-90);translate([0,+offset,0])railExtrusionByRadiusAngle(500+offset,-90);
//
// color("green")translate([0,0,20]){translate([0,-offset,0])railExtrusionByRadiusLength(500+offset,0.5*PI*(500+offset));translate([0,+offset,0])railExtrusionByRadiusLength(500-offset,0.5*PI*(500-offset));translate([0,-offset,0])railExtrusionByRadiusLength(500,0);translate([0,+offset,0])railExtrusionByRadiusLength(500,0);translate([0,-offset,0])railExtrusionByRadiusLength(500-offset,-0.5*PI*(500-offset));translate([0,+offset,0])railExtrusionByRadiusLength(500+offset,-0.5*PI*(500+offset));}
//
// color("red")translate([0,0,40]){translate([0,-offset,0])railExtrusionByLengthAngle(0.5*PI*(500+offset),90);translate([0,+offset,0])railExtrusionByLengthAngle(0.5*PI*(500-offset),90);translate([0,-offset,0])railExtrusionByLengthAngle(500,0);translate([0,+offset,0])railExtrusionByLengthAngle(500,0);translate([0,-offset,0])railExtrusionByLengthAngle(0.5*PI*(500-offset),-90);translate([0,+offset,0])railExtrusionByLengthAngle(0.5*PI*(500+offset),-90);}
// }
//
// void testRails() {
// translate([0,-500,0])color("blue")cube([500,1000,2]);railsByRadiusAngle(500,90);railsByRadiusAngle(750,45);railsByRadiusAngle(500,0);railsByRadiusAngle(750,-45);railsByRadiusAngle(500,-90);
//
// color("green")translate([0,0,20]){railsByRadiusLength(500,500*0.5*PI);railsByRadiusLength(750,750*0.25*PI);railsByRadiusLength(500,0);railsByRadiusLength(750,-750*0.25*PI);railsByRadiusLength(500,-500*0.5*PI);}
//
// color("red")translate([0,0,40]){railsByLengthAngle(500*0.5*PI,90);railsByLengthAngle(750*0.25*PI,45);railsByLengthAngle(500,0);railsByLengthAngle(750*0.25*PI,-45);railsByLengthAngle(500*0.5*PI,-90);}
// }
//
// // testExtrusions();
// // testRails();
//
// /************************************************************************************************
// *
// * Predefined track pieces
// *
// * For curved parts, the name is Rx_d where x is radius number (R1=550mm, R2=700mm, R3=850mm, R4=1000mm) d is the angle of the entire curved part
// *
// * Constraints for curves:
// *
// * 1: d should be a factor of 360 (so that we can make a full circle) 2: d should be a multiple of the sleeper angle in degrees (R1=2.5, R2=2, R3 = 5/3, R4 =
// * 1.5) (so that curves begin and end of a sleeper connector)
// *
// * For straight parts, the name is R_l where l is the length of the piece in mm
// *
// * Constraints for straights:
// *
// * 1: the standard sleeper spacing on straights is 2.5mm, so l must be a multiple of 2.5 (so that straights begin and end of a sleeper connector)
// *
// ************************************************************************************************/
//
// /* Radius 1 - 550mm by 2.5 degrees */
//
// void R1_30() {
// pathElement(0,0,0,[[550,2.5,CONNECTOR180],[550,2.5,STRING1],[550,2.5,STRING2],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[550,2.5],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_R1_30_C");
// }
//
// void R1_30x3() {
// // To get three on a Qidi Plus-4 plate, we rotate 99 degrees and offset by 89mm
// rot=99;offset=89;translate([0,0,0])rotate([0,0,rot])R1_30();translate([0,offset,0])rotate([0,0,rot])R1_30();translate([0,2*offset,0])rotate([0,0,rot])R1_30();
// }
//
// void circle_R1_30() {
// rotate([0,0,0])translate([550,0,0])R1_30();rotate([0,0,30])translate([550,0,0])R1_30();rotate([0,0,60])translate([550,0,0])R1_30();rotate([0,0,90])translate([550,0,0])R1_30();rotate([0,0,120])translate([550,0,0])R1_30();rotate([0,0,150])translate([550,0,0])R1_30();rotate([0,0,180])translate([550,0,0])R1_30();rotate([0,0,210])translate([550,0,0])R1_30();rotate([0,0,240])translate([550,0,0])R1_30();rotate([0,0,270])translate([550,0,0])R1_30();rotate([0,0,300])translate([550,0,0])R1_30();rotate([0,0,330])translate([550,0,0])R1_30();
// }
//
// void semicircle_R1_30() {
// rotate([0,0,0])translate([550,0,0])R1_30();rotate([0,0,30])translate([550,0,0])R1_30();rotate([0,0,60])translate([550,0,0])R1_30();rotate([0,0,90])translate([550,0,0])R1_30();rotate([0,0,120])translate([550,0,0])R1_30();rotate([0,0,150])translate([550,0,0])R1_30();
// }
//
// void semicircle_R1_30() {
// rotate([0,0,0])translate([550,0,0])R1_30();rotate([0,0,30])translate([550,0,0])R1_30();rotate([0,0,60])translate([550,0,0])R1_30();rotate([0,0,90])translate([550,0,0])R1_30();rotate([0,0,120])translate([550,0,0])R1_30();rotate([0,0,150])translate([550,0,0])R1_30();
// }
//
// void quartercircle_R1_30() {
// rotate([0,0,0])translate([550,0,0])R1_30();rotate([0,0,30])translate([550,0,0])R1_30();rotate([0,0,60])translate([550,0,0])R1_30();
// }
//
// /* Radius 2 - 700mm by 2.0 degrees */
//
// void R2_20() {
// pathElement(0,0,0,[[700,2,CONNECTOR180],[700,2,STRING1],[700,2,STRING2],[700,2],[700,2],[700,2],[700,2],[700,2],[700,2],[700,2],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_R2_20_C");
// }
//
// void circle_R2_20() {
// rotate([0,0,0])translate([700,0,0])R2_20();rotate([0,0,20])translate([700,0,0])R2_20();rotate([0,0,40])translate([700,0,0])R2_20();rotate([0,0,60])translate([700,0,0])R2_20();rotate([0,0,80])translate([700,0,0])R2_20();rotate([0,0,100])translate([700,0,0])R2_20();rotate([0,0,120])translate([700,0,0])R2_20();rotate([0,0,140])translate([700,0,0])R2_20();rotate([0,0,160])translate([700,0,0])R2_20();rotate([0,0,180])translate([700,0,0])R2_20();rotate([0,0,200])translate([700,0,0])R2_20();rotate([0,0,220])translate([700,0,0])R2_20();rotate([0,0,240])translate([700,0,0])R2_20();rotate([0,0,260])translate([700,0,0])R2_20();rotate([0,0,280])translate([700,0,0])R2_20();rotate([0,0,300])translate([700,0,0])R2_20();rotate([0,0,320])translate([700,0,0])R2_20();rotate([0,0,340])translate([700,0,0])R2_20();
// }
//
// /* Radius 3 - 850mm by 5/3 degrees */
//
// void R3_20() {
// pathElement(0,0,0,[[850,5/3,CONNECTOR180],[850,5/3,STRING1],[850,5/3,STRING2],
//
// [850,5/3],[850,5/3],[850,5/3],
//
// [850,5/3],[850,5/3],[850,5/3],
//
// [850,5/3],[850,5/3],[850,5/3],
//
// [0,0,CONNECTOR]],"Adrian Johnstone","AJTT_R3_20_C");
// }
//
// void circle_R3_20() {
// rotate([0,0,0])translate([850,0,0])R3_20();rotate([0,0,20])translate([850,0,0])R3_20();rotate([0,0,40])translate([850,0,0])R3_20();rotate([0,0,60])translate([850,0,0])R3_20();rotate([0,0,80])translate([850,0,0])R3_20();rotate([0,0,100])translate([850,0,0])R3_20();rotate([0,0,120])translate([850,0,0])R3_20();rotate([0,0,140])translate([850,0,0])R3_20();rotate([0,0,160])translate([850,0,0])R3_20();rotate([0,0,180])translate([850,0,0])R3_20();rotate([0,0,200])translate([850,0,0])R3_20();rotate([0,0,220])translate([850,0,0])R3_20();rotate([0,0,240])translate([850,0,0])R3_20();rotate([0,0,260])translate([850,0,0])R3_20();rotate([0,0,280])translate([850,0,0])R3_20();rotate([0,0,300])translate([850,0,0])R3_20();rotate([0,0,320])translate([850,0,0])R3_20();rotate([0,0,340])translate([850,0,0])R3_20();
// }
//
// void semicircle_R3_20() {
// rotate([0,0,0])translate([850,0,0])R3_20();rotate([0,0,20])translate([850,0,0])R3_20();rotate([0,0,40])translate([850,0,0])R3_20();rotate([0,0,60])translate([850,0,0])R3_20();rotate([0,0,80])translate([850,0,0])R3_20();rotate([0,0,100])translate([850,0,0])R3_20();rotate([0,0,120])translate([850,0,0])R3_20();rotate([0,0,140])translate([850,0,0])R3_20();rotate([0,0,160])translate([850,0,0])R3_20();
// }
//
// /* Straights */
//
// void S100() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[0,0,CONNECTOR]],"Adrian Johnstone","AJTT_S100_C");
// }
//
// void S200() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian Johnstone","AJTT_S200_C");
// }
//
// void S300() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S300_C");
// }
//
// void S400() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S400_C");
// }
//
// void S500() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S500_C");
// }
//
// void S600() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S600_C");
// }
//
// void S700() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S700_C");
// }
//
// void S800() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S800_C");
// }
//
// void S900() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S900_C");
// }
//
// void S1000() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]],"Adrian
// Johnstone","AJTT_S1000_C");
// }
//
// void S200x4() {
// translate([60,0,0])rotate([0,0,0])S200();translate([150,0,0])rotate([0,0,0])S200();translate([240,0,0])rotate([0,0,0])S200();translate([250,250,0])rotate([0,0,90])S200();
// }
//
// void S100x8() {
// translate([60,0,0])rotate([0,0,0])S100();translate([150,0,0])rotate([0,0,0])S100();translate([240,0,0])rotate([0,0,0])S100();
//
// translate([60,110,0])rotate([0,0,0])S100();translate([150,110,0])rotate([0,0,0])S100();translate([240,110,0])rotate([0,0,0])S100();
//
// translate([160,260,0])rotate([0,0,90])S100();translate([270,260,0])rotate([0,0,90])S100();
// }
//
// void S300x3() {
// translate([0,60,0])rotate([0,0,94])S300();translate([0,155,0])rotate([0,0,94])S300();translate([0,250,0])rotate([0,0,94])S300();
// }
// // connector();
//
// // S100();
// // S100x8();
// // S200();
// // S200x4();
// // S300(); // Will fit diagonally - rotate by 94 degrees to get near-horizontal fit with three per plate
// // S300x3();
// // S400(); // Does not fit on Qidi 4+ bed
//
// // R1 has 2.5 degree sleeper spacing
// // R1_20(); // 8 sleeper segments
// // R1_22_5(); // 9 sleeper segments
//
// // R1_30(); // 12 sleeper segments
// // R1_30x3(); // 3 R1_30 pieces, oriented for a single print on a 305mm x 305mm bed
// // semicircle_R1_30();
// // circle_R1_30();
//
// // R2 has 2 degree sleeper spacing
// // R2_20(); // 10 sleeper segments
// // R2_30(); // 15 sleeper segments - will not fit on Q4+ bed
// // circle_R2_20();
//
// // R3 has 5/3 (1.666.) degree spacing
// // R3_20(); // 12 sleeper segments
// // circle_R3_20();
//
// // R3 has 1.5 degree spacing
// // R4_15(); // 10 sleeper segments
//
// /*
// *
// * Tables
// *
// */
// void table(double long, double short){
//
// difference() {
// color("black") cube([long,short,1], center=true);
// cube([long-10,short-10,2], center=true);
// }
//
// }
//
// void M_320() { // 32 cm straight multi gauge
// rad=24.61538462*G1G3factor;angle=0;pathElement(0,0,0,[[rad,angle,CONNECTOR180],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[0,angle,CONNECTOR]]);
// }
// // M_320();
//
// void marklinAdapter() {
// pathElement(0,0,0,[[10.5,0,NOSLEEPER],[0,0,CONNECTOR]]);
// }
//
// void clip(double length,double cadence){
//
// difference(){
// translate([-2.5,-length/2,0]) cube([5,length, 5]);
// translate([0,-cadence/2,0]) {sleeper(); translate([0,cadence, 0]) sleeper();}
// translate([-5, -5, 1]) cube([10,10,10]);
// }
//
// }
// // rotate([0,180,0]) clip(33,21);
// // marklinAdapter();
//
// /********************************************************************************
// *
// * Diamond crossings
// *
// *********************************************************************************/
//
// void crossingStraight() {
// rad=24.55038462;angle=0;rotate([0,0,-45])pathElement(0,0,0,[[rad,0,CONNECTOR180],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[0,0,CONNECTOR]]);
// }
//
// void crossingMule() {
// translate([-550-19.07,0,0])rotate([0,0,-15]){circle_R1_30();translate([550,0,0])rotate([0,0,45.12])color("red",0.2)crossingStraight();}translate([550+19.07,0,0])rotate([0,0,15]){rotate([0,0,180-30])circle_R1_30();translate([-550,0,0])rotate([0,0,44.88])color("green",0.2)crossingStraight();}
// }
// // crossingMule();
//
// void diamondStraight_R1_30() {
// rad=23.928;angle=0;pathElement(0,0,0,[[rad,0,CONNECTOR180],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[rad,angle],[0,0,CONNECTOR]]);
// }
//
// void diamond_R1_30(){
//
// difference(){
//
// union(){
// rotate([0,0,15]) translate([0,-150,0]) diamondStraight_R1_30();
// rotate([0,0,-15]) translate([0,-150,0]) diamondStraight_R1_30();
// }
//
// translate([-22.25,0,8.71]) rotate([0,0,105]) cube([40,2,3], center=true);
// translate([-22.25,0,8.71]) rotate([0,0,-105]) cube([20,2,3], center=true);
//
// translate([ 22.25,0,8.71]) rotate([0,0,105]) cube([40,2,3], center=true);
// translate([ 22.25,0,8.71]) rotate([0,0,-105]) cube([20,2,3], center=true);
//
// translate([+0.28,82,8.71]) rotate([0,0,105]) cube([40,2,3], center=true);
// translate([+0.60,85.3,8.71]) rotate([0,0,-105]) cube([40,2,3], center=true);
//
// translate([+0.28,-84.1,8.71]) rotate([0,0,105]) cube([40,2,3], center=true);
// #translate([+0.60,-81.3,8.71]) rotate([0,0,-105]) cube([40,2,3], center=true);
// }
//
// }
//
// // diamond_R1_30();
//
/// ***************************************************************************
// *
// * Layout experiments
// *
// ***************************************************************************/
//
// void tablesTrestle(){
// double long = 72*25.4;
// double short = 30*25.4;
// color("blue")
//
// union(){
// rotate([0,0,90]) table(long, short);
// translate([-1*short, 0, 0]) rotate([0,0,90]) table(long, short);
// translate([ 1*short, 0, 0]) rotate([0,0,90]) table(long, short);
// }
//
// }
//
// void tablesIKEA(){
// double long = 1200;
// double short = 600;
// color("red")
//
// union(){
// translate([0.5*long, 0, -2]) table(long, short);
// translate([-0.5*long, 0, -2]) table(long, short);
//
// translate([0.5*long, short, -2]) table(long, short);
// translate([-0.5*long, short, -2]) table(long, short);
//
// translate([0.5*long, -short, -2]) table(long, short);
// translate([-0.5*long, -short, -2]) table(long, short);
// }
//
// }
//
// void exhibitionOvalWithTwoPassingLoops() {
// translate([+250,0,0])rotate([0,0,-90])semicircle_R3_20();translate([-250,0,0])rotate([0,0,90])semicircle_R3_20();translate([250,850,0])rotate([0,0,90])S500();translate([250,-850,0])rotate([0,0,90])S500();
// // translate([300,+850-120,0]) rotate([0,0,90]) S600();
// // translate([300,+850-2*120,0]) rotate([0,0,90]) S600();
//
// translate([0,850-150,0])rotate([0,0,90])S500();translate([500,850-150,0])rotate([0,0,90])S500();translate([-520,850-150-550,0])rotate([0,0,+90])quartercircle_R1_30();translate([+520,850-150-550,0])rotate([0,0,0])quartercircle_R1_30();
//
// translate([0,-850+150,0])rotate([0,0,90])S500();translate([500,-850+150,0])rotate([0,0,90])S500();translate([-520,-850+150+550,0])rotate([0,0,180])quartercircle_R1_30();translate([+520,-850+150+550,0])rotate([0,0,-90])quartercircle_R1_30();
// }
//
// // exhibitionOvalWithTwoPassingLoops();
// // tablesTrestle();
// // tablesIKEA();
//
// void G1MRA80Tables(){
// double long = 72*25.4;
// double short = 30*25.4;
// color("blue")
//
// union(){
// translate([-long/2, 0.5*short, 0]) table(long, short);
// translate([+long/2, 0.5*short, 0]) table(long, short);
// translate([-long/2, -0.5*short, 0]) table(long, short);
// translate([+long/2, -0.5*short, 0]) table(long, short);
// translate([-long/2, 1.5*short, 0]) table(long, short);
// translate([+long/2, 1.5*short, 0]) table(long, short);
// translate([-long/2, -1.5*short, 0]) table(long, short);
// translate([+long/2, -1.5*short, 0]) table(long, short);
// }
//
// }
//
// void G1MRA80Straight() {
// pathElement(0,0,0,[[25,0,CONNECTOR180],[25,0,STRING1],[25,0,STRING2],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[25,0],[0,0,CONNECTOR]]);
// }
//
// void G1MRA80() {
// translate([-750,50,0])rotate([0,0,-90]){translate([-550-19.07,0,0])rotate([0,0,-15]){circle_R1_30();translate([550,0,0])rotate([0,0,45.12])color("red",0.2)crossingStraight();}translate([550+19.07,0,0])rotate([0,0,15]){rotate([0,0,90-15])semicircle_R1_30();translate([-550,0,0])rotate([0,0,44.88])color("green",0.2)crossingStraight();}translate([850+19.07-100,0,0])rotate([0,0,15]){rotate([0,0,-90-15])semicircle_R1_30();}translate([550+19.07+200,550,0])rotate([0,0,90])S200();translate([550+19.07+200,-550,0])rotate([0,0,90])S200();
//
// translate([550+19.07+300,1500,0])rotate([0,0,-90])semicircle_R1_30();translate([-(550+19.07),1500,0])rotate([0,0,90])semicircle_R1_30();
//
// translate([550+19.0+300,1500-550,0])rotate([0,0,90])G1MRA80Straight();translate([550+19.0+300,1500+550,0])rotate([0,0,90])G1MRA80Straight();
//
// translate([850+19.07,950+1100,0])rotate([0,0,90])S300();}
// }
//
// // translate([0,100,0]) G1MRA80();
// // G1MRA80Tables();
//
// void rough_R1_turnout_left() {
// S300();
// R1_30();
// }
//
// void reverse_R1_30() {
// translate([R1-R1*cos(30),R1*sin(30),0])rotate([0,0,180-30])R1_30();
// }
//
// void rough_R1_turnout_right() {
// S300();
// reverse_R1_30();
// }
//
// void inglenook533() {
// S900(); // headshunt - 300 + 3 * 200 = 900
// translate([0,900,0])color("blue")rough_R1_turnout_left();translate([-(550-550*cos(30)),900+550*sin(30),0])rotate([0,0,30])color("red")rough_R1_turnout_right();
//
// translate([0,1200,0])S1000(); // 5-wagon siding
//
// translate([-2*(550-550*cos(30)),900+2*550*sin(30),0])S600(); // 3-wagon siding
//
// translate([-8-3*(550-550*cos(30)),-18+900+2*550*sin(30),0])rotate([0,0,30])reverse_R1_30(); // 3-wagon siding
// translate([-8-4*(550-550*cos(30)),-18+900+3*550*sin(30),0])S400(); // 3-wagon siding
//
// }
//
// void inglenook322() {
// S700(); // headshunt - 300 + 2 * 200 = 700
// translate([0,700,0])color("blue")rough_R1_turnout_left();translate([-(550-550*cos(30)),700+550*sin(30),0])rotate([0,0,30])color("red")rough_R1_turnout_right();
//
// translate([0,1000,0])S600(); // 3-wagon siding
//
// translate([-2*(550-550*cos(30)),700+2*550*sin(30),0])S400(); // 2-wagon siding
//
// translate([-8-3*(550-550*cos(30)),-18+700+2*550*sin(30),0])rotate([0,0,30])reverse_R1_30(); // 2-wagon siding
// translate([-8-4*(550-550*cos(30)),-18+700+3*550*sin(30),0])S100();
// }
//
// /*
// * Circumference of R1 circle is 2*550*pi = 3455.75mm 5 wagons = 1000mm, or 360*1000/3455.75 degree arc = 105 degrees 3 wagons = 600mm or 62.5 degrees (aprox
// * 60) 3 wagons+loco = 900mm or 93.75 degrees (aprox 90)
// */
// void curlyInglenook533() {
// translate([0,R1,0])rotate([0,0,-180])quartercircle_R1_30();rotate([0,0,-90])rough_R1_turnout_left();translate([300,0,0])rotate([0,0,-90])rough_R1_turnout_left();translate([300-26,550-550*cos(30),0])rotate([0,0,-60])S1000();translate([600-26,550-550*cos(30),0])rotate([0,0,-60])S600();
//
// translate([600,0,0])rotate([0,0,-90])S600();
//
// }
//
// // rotate([0,0,-90]) inglenook533();
// // rotate([0,0,-90]) inglenook322();
//
// // rough_R1_turnout_left();
// // rough_R1_turnout_right();
//
// public void createWorld() {
// board(boardX, boardY).setTranslateX(boardX * -1.5);
// board(boardX, boardY).setTranslateX(boardX * -0.5);
// board(boardX, boardY).setTranslateX(boardX * 0.5);
// board(boardX, boardY).setTranslateX(boardX * 1.5);
//
// exhibitionOvalWithTwoPassingLoops();
//
// translate([-300,-850+300,0]) curlyInglenook533();
// }
// }

package ski;
public class T0 { public static void main(String[] a){ Hill h=Hill.make(0); for(float d=60;d<900;d+=120) System.out.println(d+" near "+h.y(0,-d)+" far "+h.far(0,d)+" cx "+h.cx(d)+" hw "+h.hw(d)); } }

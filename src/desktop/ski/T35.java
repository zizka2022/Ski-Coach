package ski;
/** how many triangles each kind of parked car, station figure and chair has */
public class T35 { public static void main(String[] v) throws Exception { Bench.gl(); for(int k=0;k<Car.KINDS;k++) System.out.print(Car.make(k,true).n/3+"/"+Car.make(k,false).n/3+" "); System.out.println(); for(int i=0;i<Town.FIG;i++) System.out.print(Town.figure(i).n/3+" "); System.out.println(); System.out.println(Geo.chair(true,6,3,true,0,1).n/3+" "+Geo.chair(false,4,3,false,0,1).n/3+" pylon "+Geo.pylon().n/3); } }

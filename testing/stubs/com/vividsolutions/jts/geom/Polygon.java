package com.vividsolutions.jts.geom;
public class Polygon implements java.io.Serializable { private final Coordinate[] c; public Polygon(Coordinate[] c){this.c=c;} public Coordinate[] getCoordinates(){return c;} }

/*
 * Novosoft Metadata Framework for Java.
 * Copyright (C) 1999-2001, NovoSoft.
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Library General Public
 * License as published by the Free Software Foundation; either
 * version 2 of the License, or (at your option) any later version.
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Library General Public License for more details.
 *
 * You should have received a copy of the GNU Library General Public
 * License along with this library; if not, write to the
 * Free Software Foundation, Inc., 59 Temple Place - Suite 330,
 * Boston, MA  02111-1307, USA. The text of license can be also found
 * at http://www.gnu.org/copyleft/lgpl.html
 */
package ru.novosoft.mdf.generator;

import java.io.IOException;
import java.util.Iterator;
import ru.novosoft.mdf.mof.model.MDataType;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnumLabel;

/**
 *  generator for enumerations
 *
 * @author    const
 * @author    mirt
 * @since     0.0.1
 */
public final class GenMMEnum extends GenMMInterfaceWriter
{
  /**
   *  Constructor for the GenMMEnum object
   *
   * @param  g                generator
   * @param  c                class to generate
   * @exception  IOException  if somethis will go wrong
   * @since                   0.0.1
   */
  GenMMEnum( GenMM g, MDataType c ) throws IOException
  {
    super( g, getInterfacePackage( g, c.getContainer() ), getInterfaceName( g, c.getName() ) + ".java" );
    String nm = getInterfaceName( g, c.getName() );
    try
    {
      prolog();
      line( "package " + getInterfacePackage( g, c.getContainer() ) + ";" );
      sline( "import java.util.HashMap;" );
      line();
      line( "public final class " + nm + " implements java.io.Serializable" );
      sblock();
      line( "private final transient int _value;" );
      line( "private final String _name;" );
      line( "private final static HashMap _name2literal = new HashMap();" );
      line( "private final static HashMap _value2literal = new HashMap();" );
      line( "private " + nm + "(int n, String name)" );
      sblock();
      line( "this._value = n;" );
      line( "this._name = name;" );
      line( "_name2literal.put(name,this);" );
      line( "_value2literal.put(Integer.valueOf(n),this);" );
      eblock();
      line( "public static " + nm + " forName(String name)" );
      sblock();
      line( "return (" + nm + ")_name2literal.get(name);" );
      eblock();
      line( "public static " + nm + " forValue(int n)" );
      sblock();
      line( "return (" + nm + ")_value2literal.get(Integer.valueOf(n));" );
      eblock();
      line( "public int getValue()" );
      sblock();
      line( "return _value;" );
      eblock();
      line( "public String getName()" );
      sblock();
      line( "return _name;" );
      eblock();

      line( "protected Object readResolve() throws java.io.ObjectStreamException" );
      sblock();
      line( "return forName(_name);" );
      eblock();
      CorbaTcEnum enumTc = ( CorbaTcEnum ) c.getTypeCode();
      Iterator<CorbaTcEnumLabel> i = enumTc.getLabels().iterator();
      int n = 0;
      while ( i.hasNext() )
      {
        genConstant( nm, unprefixEnumLabel( c, i.next() ), n++ );
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate code for constant
   *
   * @param  nm  data type name
   * @param  l   enumeration label
   * @param  n   ordinal number
   * @since      0.0.1
   */
  void genConstant( String nm, String l, int n )
  {
    String ec = convertEnumValue( l ).toUpperCase();
    String eic = "_" + ec;
    line( "public static final int " + eic + " = " + n + ";" );
    line( "public static final " + nm + " " + ec + " = new " + nm + "(" + n + ",\"" + l + "\");" );
  }


  /**
   *  convert enumeration label to java style constant
   *
   * @param  s  label to convert
   * @return    constant name
   * @since     0.0.1
   */
  public static String convertEnumValue( String s )
  {
    return getId3( s );
  }

}


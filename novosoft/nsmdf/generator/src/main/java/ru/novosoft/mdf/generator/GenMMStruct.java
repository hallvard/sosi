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
import ru.novosoft.mdf.xmi.corba.CorbaTcField;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;

/**
 *  Generator of structs
 *
 * @author    mirt
 * @author    const
 * @since     0.0.1
 */
public final class GenMMStruct extends GenMMInterfaceWriter
{
  /**
   *  Constructor for the GenMMStruct object
   *
   * @param  g                generator
   * @param  c                type to generate
   * @exception  IOException  something wrong happened
   * @since                   0.0.1
   */
  GenMMStruct( GenMM g, MDataType c ) throws IOException
  {
    super( g, getInterfacePackage( g, c.getContainer() ), getInterfaceName( g, c.getName() ) + ".java" );
    String nm = getInterfaceName( g, c.getName() );
    try
    {
      prolog();
      line( "package " + getInterfacePackage( g, c.getContainer() ) + ";" );
      sline( "import java.util.HashMap;" );
      line();
      line( "public class " + nm + " extends ru.novosoft.mdf.MDFStruct");
      sblock();
      CorbaTcStruct structTc = ( CorbaTcStruct ) c.getTypeCode();
      Iterator<CorbaTcField> i = structTc.getFields().iterator();
      while ( i.hasNext() )
      {
        genField( i.next() );
      }
      line( "public " + nm + "()" );
      sblock();
      eblock();
      line( "public " + nm + "(" + nm + " arg)" );
      sblock();
      i = structTc.getFields().iterator();
      while ( i.hasNext() )
      {
        CorbaTcField ctf = ( CorbaTcField ) i.next();
        line( "this." + ctf.getName() + " = arg." + ctf.getName() + ";" );
      }
      eblock();
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate code for field
   *
   * @param  field  field
   * @since         0.0.1
   */
  public void genField( CorbaTcField field )
  {
    line( "private " + getJavaType( field.getType() ) + " " + field.getName() + ";" );
    genSetter( field );
    genGetter( field );
  }


  /**
   *  Generate getter for structs
   *
   * @param  field  field for which code is generated
   * @since         0.0.1
   */
  public void genGetter( CorbaTcField field )
  {
    line( "public " + getJavaType( field.getType() ) + " " + getter( field.getName() ) );
    sblock();
    line( "return " + field.getName() + ";" );
    eblock();
  }


  /**
   *  Generate setter for structs
   *
   * @param  field  field for which code is generated
   * @since         0.0.1
   */
  public void genSetter( CorbaTcField field )
  {
    line( "public void " + setter( field.getName(), getJavaType( field.getType() ) + " arg" ) );
    sblock();
    line( "mdfPreModify();" );
    line( field.getName() + " = arg;" );
    eblock();
  }
}


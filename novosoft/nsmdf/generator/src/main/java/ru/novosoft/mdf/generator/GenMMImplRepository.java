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
import java.io.*;// io primitives
import java.util.*;// collection classes
import ru.novosoft.mdf.*;
import ru.novosoft.mdf.mof.model.*;
import ru.novosoft.mdf.xmi.corba.*;

/**
 *  Generator for repositories
 *
 * @author    const
 * @author    dida
 * @since     0.0.1
 */
public class GenMMImplRepository extends GenMMImplWriter
{
  /**
   *  name of the repostory being generated
   *
   * @since 0.0.1
   */
  String name;


  /**
   *  Constructor for the GenMMUMLRepositoryImpl object
   *
   * @param  g                generator
   * @param  r                repository
   * @exception  IOException  IO exception
   * @since                   0.0.1
   */
  GenMMImplRepository( GenMM g, MDFRepository r ) throws IOException
  {
    super( g, g.getProperty( "impl.repository.package" ), g.getProperty( "impl.repository.name" ) + ".java" );
    String nm = g.getProperty( "impl.repository.name" );
    name =nm;
    try
    {
      prolog();
      line( "package " + g.getProperty( "impl.repository.package" ) + ";" );
      line( "import ru.novosoft.mdf.impl.*;" );
      line( "import ru.novosoft.mdf.xmi.*;" );
      line( "import ru.novosoft.mdf.*;" );
      println();
      line( "public class " + nm + " extends ru.novosoft.mdf.impl.MDFRepositoryImpl" );
      sblock();
      {
        line( "public " + nm + "()" );
        sblock();
        {
        }
        eblock();
        println();
        generateCreateByClassMethod();
        generateGetMetaObject();
        generateXMISupport();
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate method "MDFElement create(Class cls)"
   *
   * @since    0.0.1
   */
  public void generateCreateByClassMethod()
  {
    println();
    line( "public MDFElement create(Class cls)" );
    sblock();
    {
      for ( Iterator i = getGenerator().getAllClasses().iterator(); i.hasNext();  )
      {
        MClass cl = ( MClass ) i.next();
        if ( !cl.getIsAbstract() )
        {
          sif( "cls == " + getJavaType( cl ) + ".class" );
          {
            line( "return new " + getImplJavaType( cl ) + "(this);" );
          }
          eif();
        }
      }
      line( "throw new RuntimeException(\"Unknow class: \" + cls.getName());" );
    }
    eblock();
  }


  /**
   *  generate method "MDFElement create(Class cls)"
   *
   * @since    0.0.1
   */
  public void generateXMISupport()
  {
    println();
    line( "public XMIReader getXMIReader( String xmiVersion )" );
    sblock();
    {
      line( "return new "+name+"XMIReader();" );
    }
    eblock();
    println();
    line( "public XMIWriter getXMIWriter( String xmiVersion )" );
    sblock();
    {
      line( "return new "+name+"XMIWriter();" );
    }
    eblock();
  }


  /**
   *  generate method "Object getMetaObject(Class cls)"
   *
   * @since    0.0.1
   */
  public void generateGetMetaObject()
  {
    println();
    line( "public ru.novosoft.mdf.meta.MDFMetaObject getMetaObject(Class cls)" );
    sblock();
    {
      for ( Iterator i = getGenerator().getAllAssociations().iterator(); i.hasNext();  )
      {
        MAssociation a = ( MAssociation ) i.next();
        if ( !a.getIsDerived() )
        {
          sif( "cls == " + getJavaType( a ) + ".class" );
          {
            line( "return new " + getImplJavaType( a ) + "();" );
          }
          eif();
        }
      }
      line( "throw new RuntimeException(\"Unknow class: \" + cls.getName());" );
    }
    eblock();
  }

}


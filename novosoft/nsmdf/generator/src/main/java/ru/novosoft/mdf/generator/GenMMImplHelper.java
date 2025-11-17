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
 *  generator for helper interface
 *
 * @author    dida
 * @author    const
 * @since     0.0.1
 */
public class GenMMImplHelper extends GenMMImplWriter
{
  /**
   *  Constructor for the GenMMImplHelper object
   *
   * @param  g                generator
   * @param  c                class to generate
   * @exception  IOException  exception to throw
   * @since                   0.0.1
   */
  GenMMImplHelper( GenMM g, MClass c ) throws IOException
  {
    super( g, getImplPackage( g, c.getContainer() ), getImplName( g, c.getName() ) + "Helper.java" );
    String nm = getImplName( g, c.getName() ) + "Helper";
    try
    {
      prolog();

      line( "package " + getImplPackage( g, c.getContainer() ) + ";" );
      println();

      sline( "public interface " + nm );
      println( " extends " + getJavaType( c ) );
      sblock();

      Collection tes = getElementsByType( c );
      for ( Iterator i = tes.iterator(); i.hasNext();  )
      {
        MTypedElement ty = ( MTypedElement ) i.next();
        if ( ty instanceof MAssociationEnd )
        {
          MAssociationEnd te = ( MAssociationEnd ) ty;
          MAssociationEnd oe = getOppositeEnd( te );
          MReference r = getReference( oe );
          if ( r == null )
          {
            generateAssociationEnd( te, oe );
          }
          if ( !oe.getMultiplicity().getIsOrdered() )
          {
            generateRefUnref( r, te, oe );
          }
        }
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate internal methods for association end
   *
   * @param  te  this end
   * @param  oe  opposite end
   * @param  r   reference that refer to opposite end
   * @since      0.0.1
   */
  void generateRefUnref( MReference r, MAssociationEnd te, MAssociationEnd oe )
  {
    String t = getJavaType( oe.getType() );// type of feature
    line( "void " + ref( oe, t + " __arg" ) + ";" );
    line( "void " + unref( oe, t + " __arg" ) + ";" );
  }


  /**
   *  generate internal methods for association end
   *
   * @param  te  this end
   * @param  oe  opposite end
   * @since      0.0.1
   */
  void generateAssociationEnd( MAssociationEnd te, MAssociationEnd oe )
  {
    MMultiplicityType m = oe.getMultiplicity();
    String t = getJavaType( oe.getType() );// type of feature
    // name of feature
    String nm = getGenerator().genName( oe );
    if ( m.getUpper() > 1 || m.getUpper() == -1 )
    {
      // collection
      String c;// type of collection to use
      if ( m.getIsOrdered() )
      {
        c = list;
      }
      else if ( m.getIsUnique() )
      {
        c = set;
      }
      else
      {
        c = bag;
      }
      line( c + " " + getter( nm ) + ";" );
      line( "void " + setter( nm, c + " _arg" ) + ";" );
      line( "void " + adder( nm, t + " _arg" ) + ";" );
      line( "void " + remover( nm, t + " _arg" ) + ";" );
      if ( m.getIsOrdered() )
      {
        line( t + " " + getterAt( nm, "int _pos" ) + ";" );
        line( "void " + setterAt( nm, "int _pos", t + " _arg" ) + ";" );
        line( "void " + adderAt( nm, "int _pos", t + " _arg" ) + ";" );
        line( "void " + removerAt( nm, "int _pos" ) + ";" );
      }
    }
    else if ( m.getUpper() == 1 )
    {
      line( t + " " + getter( nm ) + ";" );
      line( "void " + setter( nm, t + " _arg" ) + ";" );
    }
    else
    {
      throw new RuntimeException( "bad multiplicity " + m.getUpper() );
    }
  }


  /**
   *  Check if helper will contain anythig at all
   *
   * @param  g  generator
   * @param  c  class to check
   * @return    Boolean.TRUE if helper will not be empty, Boolean.FALSE if it
   *      will be empty and therefore unneeded.
   * @since     0.0.1
   * @todo      real implementation
   */
  public static Boolean checkEmptyHelper( GenMM g, MClass c )
  {
    // do real implementation
    return Boolean.TRUE;
  }
}


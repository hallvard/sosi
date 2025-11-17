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
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAttribute;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MMultiplicityType;
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MStructuralFeature;

/**
 *  generator for interface of the object
 *
 * @author    const
 * @author    mirt
 * @author    dida
 * @since     0.0.1
 */
public final class GenMMClass extends GenMMInterfaceWriter
{
  /**
   *  Constructor for the GenMMClass object
   *
   * @param  g                generator
   * @param  c                class to generate
   * @exception  IOException  in case something bad will happen
   * @since                   0.0.1
   */
  GenMMClass( GenMM g, MClass c ) throws IOException
  {
    super( g, getInterfacePackage( g, c.getContainer() ), getInterfaceName( g, c.getName() ) + ".java" );
    String nm = getInterfaceName( g, c.getName() );
    try
    {
      prolog();

      line( "package " + getInterfacePackage( g, c.getContainer() ) + ";" );
      println();
      sline( "public interface " + nm );
      Iterator<MClass> i = c.getSupertypes().iterator();
      if ( i.hasNext() == false )
      {
        print( " extends " );
        print( "ru.novosoft.mdf.MDFElement" );
      }
      boolean first = true;
      while ( i.hasNext() )
      {
        MClass sc = ( MClass ) i.next();
        if ( first )
        {
          print( " extends " );
          first = false;
        }
        else
        {
          print( ", " );
        }
        print( getJavaType( sc ) );
      }
      println();
      sblock();
      line( "// generating attributes and references " );
      i = c.getContents().iterator();
      while ( i.hasNext() )
      {
        MModelElement m = ( MModelElement ) i.next();
        if ( m instanceof MReference )
        {
          MReference r = ( MReference ) m;
          if ( !( ( MAssociation ) r.getReferencedEnd().getContainer() ).getIsDerived() )
          {
            line( "// reference : " + r.getName() );
            generateReference( r );
          }
        }
        if ( m instanceof MAttribute )
        {
          MAttribute at = ( MAttribute ) m;
          if ( !at.getIsDerived() )
          {
            line( "// attribute : " + at.getName() );
            generateAttribute( at );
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
   *  generate reference
   *
   * @param  r  reference to generate
   * @since     0.0.1
   */
  void generateReference( MReference r )
  {
    generateStructuralFeature( r );
  }


  /**
   *  generate attribute
   *
   * @param  at  attribute to generate
   * @since      0.0.1
   */
  void generateAttribute( MAttribute at )
  {
    generateStructuralFeature( at );
  }


  /**
   *  generate structural feature.
   *
   * @param  sf  structural feature to generate
   * @since      0.0.1
   * @todo       0..1 mutiplity is not supported for primitive types
   */
  void generateStructuralFeature( MStructuralFeature sf )
  {
    MMultiplicityType m = sf.getMultiplicity();
    String t = getJavaType( sf.getType() );// type of feature
    String nm = sf.getName();// name of feature
    if ( m.getUpper() > 1 || m.getUpper() == -1)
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
}


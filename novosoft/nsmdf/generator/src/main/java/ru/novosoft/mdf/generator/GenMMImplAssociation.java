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
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MMultiplicityType;

/**
 *  Generator for associations. It is quite simple one and it will be so until
 *  JMOF appearance.
 *
 * @author    const
 * @author    dida
 * @since     0.0.1
 */
public final class GenMMImplAssociation extends GenMMImplWriter
{
  /**
   *  Constructor for the GenMMImplAssociation object
   *
   * @param  g                generator
   * @param  c                association to generate
   * @exception  IOException  io probplem exception
   * @since                   0.0.1
   */
  GenMMImplAssociation( GenMM g, MAssociation c ) throws IOException
  {
    super( g, getImplPackage( g, c.getContainer() ), getImplName( g, c.getName() ) + ".java" );
    String nm = getImplName( g, c.getName() );
    try
    {
      prolog();
      line( "package " + getImplPackage( g, c.getContainer() ) + ";" );
      println();
      sline( "public final class " + nm + " implements " + getJavaType( c ) );
      println();
      sblock();
      {
        // find association ends
        MAssociationEnd ae1 = null;
        MAssociationEnd ae2 = null;
        line( "// generating association ends " );

        for ( Iterator<MModelElement> i = c.getContents().iterator(); i.hasNext();  )
        {
          MModelElement m = ( MModelElement ) i.next();
          if ( m instanceof MAssociationEnd )
          {
            if ( ae1 == null )
            {
              ae1 = ( MAssociationEnd ) m;
            }
            else
            {
              ae2 = ( MAssociationEnd ) m;
              break;// there should be no more association ends
            }
          }
        }
        generateEnd( ae1, ae2 );
        generateEnd( ae2, ae1 );
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate method for one association end
   *
   * @param  ae1  this end
   * @param  ae2  other end
   * @since       0.0.1
   */
  void generateEnd( MAssociationEnd ae1, MAssociationEnd ae2 )
  {
    MMultiplicityType m = ae2.getMultiplicity();
    String ot = getJavaType( ae2.getType() );// type of opposite end
    String tti = getImplHelperJavaType( ( MClass ) ae1.getType() );// impl type of opposite end
    String tt = getJavaType( ae1.getType() );// type of opposite end
    String nm = ae2.getName();// name of feature
    String nmi = getAssociationEndName( ae2 );// impl name of feature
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
      line( "public " + c + " " + getterName( nm ) + "(" + tt + " _arg)" );
      sblock();
      line( "return ((" + tti + ")_arg)." + getter( nmi ) + ";" );
      eblock();
      line( "public void " + setterName( nm ) + "(" + tt + " _arg, " + c + " _arg2)" );
      sblock();
      line( "((" + tti + ")_arg)." + setter( nmi, "_arg2" ) + ";" );
      eblock();
      line( "public void " + adderName( nm ) + "(" + tt + " _arg, " + ot + " _arg2)" );
      sblock();
      line( "((" + tti + ")_arg)." + adder( nmi, "_arg2" ) + ";" );
      eblock();
      line( "public void " + removerName( nm ) + "(" + tt + " _arg, " + ot + " _arg2)" );
      sblock();
      line( "((" + tti + ")_arg)." + remover( nmi, "_arg2" ) + ";" );
      eblock();
      if ( m.getIsOrdered() )
      {

        line( "public void " + adderAtName( nm ) + "(" + tt + " _arg, int pos, " + ot + " _arg2)" );
        sblock();
        line( "((" + tti + ")_arg)." + adderAt( nmi, "pos", "_arg2" ) + ";" );
        eblock();
        line( "public void " + removerAtName( nm ) + "(" + tt + " _arg, int pos)" );
        sblock();
        line( "((" + tti + ")_arg)." + removerAt( nmi, "pos" ) + ";" );
        eblock();
        line( "public void " + setterAtName( nm ) + "(" + tt + " _arg, int pos, " + ot + " _arg2)" );
        sblock();
        line( "((" + tti + ")_arg)." + setterAt( nmi, "pos", "_arg2" ) + ";" );
        eblock();
        line( "public " + ot + " " + getterAtName( nm ) + "(" + tt + " _arg, int pos)" );
        sblock();
        line( "return ((" + tti + ")_arg)." + getterAt( nmi, "pos" ) + ";" );
        eblock();
      }
    }
    else if ( m.getUpper() == 1 )
    {
      line( "public " + ot + " " + getterName( nm ) + "(" + tt + " _arg)" );
      sblock();
      line( "return ((" + tti + ")_arg)." + getter( nmi ) + ";" );
      eblock();
      line( "public void " + setterName( nm ) + "(" + tt + " _arg, " + ot + " _arg2)" );
      sblock();
      line( "((" + tti + ")_arg)." + setter( nmi, "_arg2" ) + ";" );
      eblock();
    }
    else
    {
      throw new RuntimeException( "bad multiplicity " + m.getUpper() );
    }
  }

}



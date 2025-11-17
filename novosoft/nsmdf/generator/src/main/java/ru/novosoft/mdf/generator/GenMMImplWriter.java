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
import java.util.Set;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MClassifier;
import ru.novosoft.mdf.mof.model.MIsOfType;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MNamespace;
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MRefersTo;

/**
 *  Base class for impl generator writers. It contain useful functions that
 *  could be used to create names used in impl classes. For code that works only
 *  with interfaces and impl classes, it is recomended to use this class as base
 *  class.
 *
 * @author    const
 * @author    mirt
 * @author    dida
 * @since     0.0.1
 */
public class GenMMImplWriter extends GenMMInterfaceWriter
{
  /**
   *  Constructor for the GenMMImplWriter object
   *
   * @param  generator        Generator for object
   * @param  pkg              package of java class
   * @param  file             file name to generate
   * @exception  IOException  exception thrown if there are problems
   * @since                   0.0.1
   */
  public GenMMImplWriter( GenMM generator, String pkg, String file ) throws IOException
  {
    super( generator, pkg, file );
  }


  /**
   *  Gets the Elements By Type. returns collection of typed elements
   *
   * @param  c  classifer
   * @return    collection of typed elements
   * @since     0.0.1
   */
  public Set<MModelElement> getElementsByType( MClassifier c )
  {
    MIsOfType a = (MIsOfType)c.mdfGetRepository().getMetaObject(MIsOfType.class);
    return a.getTypedElements(c);
  }


  /**
   *  Gets the name for AssociationEnd. This name will be used in getters and
   *  setters.
   *
   * @param  oe  association end
   * @return     name for association end
   * @since      0.0.1
   */
  public String getAssociationEndName( MAssociationEnd oe )
  {
    MReference r = getReference( oe );
    if ( r == null )
    {
      return getGenerator().genName( oe );
    }
    else
    {
      return r.getName();
    }
  }


  /**
   *  Gets the Reference for association end. This methos is able to handle only
   *  one reference for association end.
   *
   * @param  oe  association end for which reference should be got
   * @return     Reference or null if end do not have an association end.
   * @since      0.0.1
   */
  public MReference getReference( MAssociationEnd oe )
  {
    MRefersTo a = (MRefersTo)oe.mdfGetRepository().getMetaObject(MRefersTo.class);
    Set<MReference> c = a.getReferent(oe);
    if ( c.size() > 1 )
    {
      throw new RuntimeException( "Too many references. The program need redesign to handle this model. " + c );
    }
    if ( c.size() == 1 )
    {
      MReference r = c.iterator().next();
      return r;
    }
    else
    {
      return null;
    }
  }


  /**
   *  Gets the implementation qualified class name
   *
   * @param  c  a class
   * @return    qualified name for implmentation
   * @since     0.0.1
   */
  public String getImplJavaType( MClass c )
  {
    GenMM g = getGenerator();
    return getImplPackage( g, c.getContainer() ) +
        "." + getImplName( g, c.getName() );
  }

  /**
   *  Gets the implementation qualified class name for association
   *
   * @param  a  an association
   * @return    qualified name for implmentation
   * @since     0.0.1
   */
  public String getImplJavaType( MAssociation c )
  {
    GenMM g = getGenerator();
    return getImplPackage( g, c.getContainer() ) +
        "." + getImplName( g, c.getName() );
  }

  /**
   *  Gets the qualified name for helper interface (could return implmenation
   *  class)
   *
   * @param  c  a class
   * @return    name of helper interface
   * @since     0.0.1
   */
  public String getImplHelperJavaType( MClass c )
  {
    GenMM g = getGenerator();
    if ( g.needGenerateHelper( c ) )
    {
      return getImplPackage( g, c.getContainer() ) +
          "." + getImplName( g, c.getName() ) + "Helper";
    }
    else
    {
      return getImplJavaType( c );
    }
  }


  /**
   *  generate unref method
   *
   * @param  oe   opposite association end
   * @param  arg  argument for the method
   * @return      generated method
   * @since       0.0.1
   */
  public String unref( MAssociationEnd oe, String arg )
  {
    String nm = getAssociationEndName( oe );
    return unref( nm, arg );
  }


  /**
   *  generate unref method
   *
   * @param  nm   opposite association end name
   * @param  arg  argument for the method
   * @return      generated method
   * @since       0.0.1
   */
  public String unref( String nm, String arg )
  {
    return "internalUnrefBy" + uname( nm ) + "(" + arg + ")";
  }


  /**
   *  generate ref method
   *
   * @param  oe   opposite association end
   * @param  arg  argument for the method
   * @return      generated method
   * @since       0.0.1
   */
  public String ref( MAssociationEnd oe, String arg )
  {
    String nm = getAssociationEndName( oe );
    return ref( nm, arg );
  }


  /**
   *  generate ref method
   *
   * @param  nm   opposite association end name
   * @param  arg  argument for the method
   * @return      generated method
   * @since       0.0.1
   */
  public String ref( String nm, String arg )
  {
    return "internalRefBy" + uname( nm ) + "(" + arg + ")";
  }


  /**
   *  utility variant of ref method
   *
   * @param  o   calling object
   * @param  te  this end
   * @return     genearated statement
   * @since      0.0.1
   */
  public String refThis( MAssociationEnd te, String o )
  {
    return o + "." + ref( te, "this" ) + ";";
  }


  /**
   *  utility variant of ref method
   *
   * @param  o   calling object
   * @param  nm  this end name
   * @return     genearated statement
   * @since      0.0.1
   */
  public String refThis( String nm, String o)
  {
    return o + "." + ref( nm, "this" ) + ";";
  }


  /**
   *  utility variant of unref method
   *
   * @param  o   calling object
   * @param  te  this end
   * @return     genearated statement
   * @since      0.0.1
   */
  public String unrefThis( MAssociationEnd te, String o )
  {
    return o + "." + unref( te, "this" ) + ";";
  }


  /**
   *  utility variant of unref method
   *
   * @param  o   calling object
   * @param  nm  this end name
   * @return     genearated statement
   * @since      0.0.1
   */
  public String unrefThis( String nm, String o )
  {
    return o + "." + unref( nm, "this" ) + ";";
  }


  /**
   *  create impl name that will represent class
   *
   * @param  g    generator
   * @param  str  model element name
   * @return      Interface name
   * @since       0.0.1
   */
  public static String getImplName( GenMM g, String str )
  {
    StringBuffer rc = new StringBuffer();
    rc.append( g.getProperty( "impl.prefix" ) );
    rc.append( getId1( str ) );
    rc.append( g.getProperty( "impl.suffix" ) );
    return rc.toString();
  }


  /**
   *  create impl package name for namespace.
   *
   * @param  g   generator
   * @param  ns  namespace
   * @return     name of package
   * @since      0.0.1
   */
  public static String getImplPackage( GenMM g, MNamespace ns )
  {
    String pk = g.getProperty( "impl.package.tagId" );
    String v = ( String ) getTagValue( ns, pk );
    if ( v == null )
    {
      if ( ns.getContainer() != null )
      {
        StringBuffer rc = new StringBuffer();
        rc.append( getImplPackage( g, ns.getContainer() ) );
        rc.append( '.' );
        rc.append( getId2( ns.getName() ) );
        return rc.toString();
      }
      else
      {
        throw new RuntimeException( "cannot generate name for package: " + ns.getName() );
      }
    }
    String p = g.getProperty( "impl.package.map." + v + "." + ns.getName() );
    if ( p == null )
    {
      throw new RuntimeException( "cannot generate name for package: " + v + "." + ns.getName() );
    }
    return p;
  }

}


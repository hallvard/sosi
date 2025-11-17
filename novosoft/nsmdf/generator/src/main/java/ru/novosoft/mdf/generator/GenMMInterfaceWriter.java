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
import java.util.Collection;
import java.util.List;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MAttachesTo;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MClassifier;
import ru.novosoft.mdf.mof.model.MDataType;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MNamespace;
import ru.novosoft.mdf.mof.model.MTag;
import ru.novosoft.mdf.xmi.corba.CorbaTcAlias;
import ru.novosoft.mdf.xmi.corba.CorbaTcAny;
import ru.novosoft.mdf.xmi.corba.CorbaTcBoolean;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnumLabel;
import ru.novosoft.mdf.xmi.corba.CorbaTcFloat;
import ru.novosoft.mdf.xmi.corba.CorbaTcLong;
import ru.novosoft.mdf.xmi.corba.CorbaTcObjRef;
import ru.novosoft.mdf.xmi.corba.CorbaTcString;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;
import ru.novosoft.mdf.xmi.corba.CorbaTcTypeCode;
import ru.novosoft.mdf.xmi.corba.CorbaTcULong;
import ru.novosoft.mdf.xmi.corba.CorbaTypeCode;
import ru.novosoft.mdf.xmi.corba.XmiAny;

/**
 *  Base class for interface generator writers. It contain useful functions that
 *  could be used to create names used in intefaces. For code that works only
 *  with interfaces, it is recomended to use this class as base class.
 *
 * @author    const
 * @author    mirt
 * @author    dida
 * @since     0.0.1
 */
public class GenMMInterfaceWriter extends GenMMWriter
{
  /**
   *  Constructor for the GenMMWriter object
   *
   * @param  generator        Generator for object
   * @param  pkg              package of java class
   * @param  file             file name to generate
   * @exception  IOException  exception thrown if there are problems
   * @since                   0.0.1
   */
  public GenMMInterfaceWriter( GenMM generator, String pkg, String file ) throws IOException
  {
    super( generator, pkg, file );
  }


  /**
   *  Gets the Java type for classifier, possibly fully qualified.
   *
   * @param  c  classifier
   * @return    The Java type name
   * @since     0.0.1
   */
  public String getJavaType( MClassifier c )
  {
    GenMM g = getGenerator();
    if ( c instanceof MClass )
    {
      return getInterfacePackage( g, c.getContainer() ) +
          "." + getInterfaceName( g, c.getName() );
    }
    else if ( c instanceof MDataType )
    {
      CorbaTypeCode ctc = ( CorbaTypeCode ) ( ( MDataType ) c ).getTypeCode();
      if ( ctc instanceof CorbaTcEnum || ctc instanceof CorbaTcStruct )
      {
        return getInterfacePackage( g, c.getContainer() ) +
            "." + getInterfaceName( g, c.getName() );
      }
      else
      {
        return getJavaType( ctc );
      }
    }
    throw new RuntimeException( "could not handle classifier: "
         + c + " with name " + c.getName() );
  }


  /**
   *  Gets the Java type for association, fully qualified.
   *
   * @param  a  an association
   * @return    The Java type name
   * @since     0.0.1
   */
  public String getJavaType( MAssociation a )
  {
    GenMM g = getGenerator();
    return getInterfacePackage( g, a.getContainer() ) +
        "." + getInterfaceName( g, a.getName() );
  }


  /**
   *  get unprefixed name for enum label
   *
   * @param  dt  data type
   * @param  l   label
   * @return     unprefixed label name
   * @since      0.0.1
   */
  public String unprefixEnumLabel( MDataType dt, CorbaTcEnumLabel l )
  {
    String str = ( String ) getTagValue( dt, "org.omg.xmi.enumerationUnprefix" );
    String nm = l.getName();
    if ( str != null && nm.startsWith( str ) )
    {
      return nm.substring( str.length() );
    }
    else
    {
      return nm;
    }
  }


  /**
   *  generate setter
   *
   * @param  nm   name of feature
   * @param  arg  argument to setter
   * @return      setter
   * @since       0.0.1
   */
  public static String setter( String nm, String arg )
  {
    return setterName( nm ) + "(" + arg + ")";
  }


  /**
   *  generate setter
   *
   * @param  nm   name of feature
   * @param  arg  argument to setter
   * @param  pos  position for setter
   * @return      setter
   * @since       0.0.1
   */
  public static String setterAt( String nm, String pos, String arg )
  {
    return setterAtName( nm ) + "(" + pos + ", " + arg + ")";
  }


  /**
   *  generate setter name
   *
   * @param  nm  name of feature
   * @return     setter name
   * @since      0.0.1
   */
  public static String setterName( String nm )
  {
    return "set" + getId1( nm );
  }


  /**
   *  generate positional setter name
   *
   * @param  nm  name of feature
   * @return     setter name
   * @since      0.0.1
   */
  public static String setterAtName( String nm )
  {
    return "set" + getId1( nm ) + "At";
  }


  /**
   *  create name that will represent interface
   *
   * @param  g    generator
   * @param  str  model element name
   * @return      Interface name
   * @since       0.0.1
   */
  public static String getInterfaceName( GenMM g, String str )
  {
    StringBuffer rc = new StringBuffer();
    rc.append( g.getProperty( "interfaces.prefix" ) );
    rc.append( getId1( str ) );
    rc.append( g.getProperty( "interfaces.suffix" ) );
    return rc.toString();
  }


  /**
   *  create package name for namespace.
   *
   * @param  g   generator
   * @param  ns  namespace
   * @return     name of package
   * @since      0.0.1
   */
  public static String getInterfacePackage( GenMM g, MNamespace ns )
  {
    String pk = g.getProperty( "interfaces.package.tagId" );
    String v = ( String ) getTagValue( ns, pk );
    if ( v == null )
    {
      if ( ns.getContainer() != null )
      {
        StringBuffer rc = new StringBuffer();
        rc.append( getInterfacePackage( g, ns.getContainer() ) );
        rc.append( '.' );
        rc.append( getId2( ns.getName() ) );
        return rc.toString();
      }
      else
      {
        throw new RuntimeException( "cannot generate name for package: " + ns.getName() );
      }
    }
    String p = g.getProperty( "interfaces.package.map." + v + "." + ns.getName() );
    if ( p == null )
    {
      throw new RuntimeException( "cannot generate name for package: " + v + "." + ns.getName() );
    }
    return p;
  }


  /**
   *  Gets tag value by tagId for model element
   *
   * @param  m      model element
   * @param  tagId  tagId to look up
   * @return        value of Tag
   * @since         0.0.1
   */
  public static Object getTagValue( MModelElement m, String tagId )
  {
    // change this later when association objects will be available
    MAttachesTo a = ( MAttachesTo ) m.mdfGetRepository().getMetaObject( MAttachesTo.class );
    List<MTag> tags = a.getTag( m );
    for ( MTag t : tags )
    {
      if ( tagId.equals( t.getTagId() ) )
      {
        Collection<XmiAny> rc = t.getValues();
        if ( rc.size() != 1 )
        {
          throw new RuntimeException( "Too many values for tag use other method: " + rc );
        }
        else
        {
          XmiAny arc = rc.iterator().next();
          return arc.getValue();
        }
      }
    }
    return null;
  }


  /**
   *  Gets the Java type for typecode, possibly fully qualified.
   *
   * @param  ctc  typecode
   * @return      The Java type name
   * @since       0.0.1
   */
  public static String getJavaType( CorbaTypeCode ctc )
  {
    String nm = ctc.getName();
    while ( ctc instanceof CorbaTcAlias )
    {
      ctc = ctc.getType();
    }
    if ( ctc instanceof CorbaTcString )
    {
      return "String";
    }
    else if ( ctc instanceof CorbaTcLong )
    {
      return "int";
    }
    else if ( ctc instanceof CorbaTcFloat )
    {
      return "double";
    }
    else if ( ctc instanceof CorbaTcTypeCode )
    {
      return "ru.novosoft.mdf.xmi.corba.CorbaTypeCode";
    }
    else if ( ctc instanceof CorbaTcBoolean )
    {
      return "boolean";
    }
    else if ( ctc instanceof CorbaTcULong )
    {
      return "long";
    }
    else if ( ctc instanceof CorbaTcAny )
    {
      return "ru.novosoft.mdf.xmi.corba.XmiAny";
    }
    else if ( ctc instanceof CorbaTcObjRef )
    {
      if ( ctc.getId().equals( "IDL:org.omg.mof/Reflective/RefObject:1.0" ) )
      {
        return "ru.novosoft.mdf.MDFElement";
      }
      else if ( ctc.getId().equals( "IDL:org.omg.mof/Reflective/NamedObjectList:1.0" ) )
      {
        return "java.util.Map";
      }
      throw new RuntimeException( "CorbaTcObjRef unknown type " + ctc.getId() );
    }
    else
    {
      System.out.println( "ERROR: Unresolved data type : " + nm + " " + ctc );
      return "<<" + nm + ">>";
    }
  }


  /**
   *  generate getter
   *
   * @param  nm  name of feature
   * @return     getter
   * @since      0.0.1
   */
  public static String getter( String nm )
  {
    return getterName( nm ) + "()";
  }


  /**
   *  generate positional getter
   *
   * @param  nm   name of feature
   * @param  pos  position argument
   * @return      getter
   * @since       0.0.1
   */
  public static String getterAt( String nm, String pos )
  {
    return getterAtName( nm ) + "(" + pos + ")";
  }


  /**
   *  generate getter name
   *
   * @param  nm  name of feature
   * @return     getter
   * @since      0.0.1
   */
  public static String getterName( String nm )
  {
    return "get" + getId1( nm );
  }


  /**
   *  generate positional getter name
   *
   * @param  nm  name of feature
   * @return     getter
   * @since      0.0.1
   */
  public static String getterAtName( String nm )
  {
    return "get" + getId1( nm ) + "At";
  }


  /**
   *  Gets the Opposite End for association end
   *
   * @param  ae  association end
   * @return     opposite association end
   * @since      0.0.1
   */
  public static MAssociationEnd getOppositeEnd( MAssociationEnd ae )
  {
    MAssociation a = ( MAssociation ) ae.getContainer();
    for ( Object o : a.getContents() )
    {
      if ( o instanceof MAssociationEnd oae && o != ae )
      {
        return oae;
      }
    }
    throw new RuntimeException( "bad model, association only with one end." );
  }


  /**
   *  generate adder
   *
   * @param  nm   name of feature
   * @param  arg  argument to adder
   * @return      adder
   * @since       0.0.1
   */
  public static String adder( String nm, String arg )
  {
    return adderName( nm ) + "(" + arg + ")";
  }


  /**
   *  generate remover
   *
   * @param  nm   name of feature
   * @param  arg  argument to remover
   * @return      remover
   * @since       0.0.1
   */
  public static String remover( String nm, String arg )
  {
    return removerName( nm ) + "(" + arg + ")";
  }


  /**
   *  generate positional adder
   *
   * @param  nm   name of feature
   * @param  arg  argument to adder
   * @param  pos  position to adder
   * @return      adder
   * @since       0.0.1
   */
  public static String adderAt( String nm, String pos, String arg )
  {
    return adderAtName( nm ) + "(" + pos + ", " + arg + ")";
  }


  /**
   *  generate positional remover
   *
   * @param  nm   name of feature
   * @param  pos  position parameter
   * @return      remover
   * @since       0.0.1
   */
  public static String removerAt( String nm, String pos )
  {
    return removerAtName( nm ) + "(" + pos + ")";
  }


  /**
   *  generate adder name
   *
   * @param  nm  name of feature
   * @return     adder name
   * @since      0.0.1
   */
  public static String adderName( String nm )
  {
    return "add" + getId1( nm );
  }


  /**
   *  generate remover name
   *
   * @param  nm  name of feature
   * @return     remover name
   * @since      0.0.1
   */
  public static String removerName( String nm )
  {
    return "remove" + getId1( nm );
  }


  /**
   *  generate positional adder name
   *
   * @param  nm  name of feature
   * @return     adder name
   * @since      0.0.1
   */
  public static String adderAtName( String nm )
  {
    return "add" + getId1( nm ) + "At";
  }


  /**
   *  generate positional remover name
   *
   * @param  nm  name of feature
   * @return     remover name
   * @since      0.0.1
   */
  public static String removerAtName( String nm )
  {
    return "remove" + getId1( nm ) + "At";
  }

}


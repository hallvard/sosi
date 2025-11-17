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
 *  generator of class implementation.
 *
 * @author    const
 * @author    kamensky
 * @author    mirt
 * @author    dida
 * @since     0.0.1
 */
public class GenMMImplClass extends GenMMImplWriter
{

  /**
   *  this class. it is used in some methods
   *
   * @since    0.0.1
   */
  MClass thisClass;
  /**
   *  Set of all opposite association ends that should be implemented in this
   *  class.
   *
   * @since    0.0.1
   */
  HashSet allOtherEnds = new HashSet();
  /**
   *  Set of all attributes that should be implemented in class.
   *
   * @since    0.0.1
   */
  HashSet allAttributes = new HashSet();


  /**
   *  Constructor for the GenMMClassImpl object
   *
   * @param  g                generator
   * @param  c                class to generate
   * @exception  IOException  something happened
   * @since                   0.0.1
   */
  GenMMImplClass( GenMM g, MClass c ) throws IOException
  {
    super( g, getImplPackage( g, c.getContainer() ), getImplName( g, c.getName() ) + ".java" );
    String nm = getImplName( g, c.getName() );
    try
    {
      thisClass = c;
      prolog();
      line( "package " + getImplPackage( g, c.getContainer() ) + ";" );
      line( "import java.util.*;" );
      line( "import java.lang.reflect.Method;" );
      println();
      sline( "public " );

      if ( c.getIsAbstract() )
      {
        print( "abstract " );
      }
      print( "class " + nm );
      List scs = c.getSupertypes();
      MClass extCls = scs.size() > 0 ? ( MClass ) scs.get( 0 ) : null;
      if ( extCls == null )
      {
        print( " extends ru.novosoft.mdf.impl.MDFElementImpl" );
      }
      else
      {
        print( " extends " + getImplJavaType( extCls ) );
      }
      print( " implements " + getJavaType( c ) );
      HashSet notImpl = new HashSet();
      if ( extCls != null )
      {
        HashSet sc1 = new HashSet();
        GenMM.getAllSupertypes( c, notImpl );
        GenMM.getAllSupertypes( extCls, sc1 );
        notImpl.removeAll( sc1 );
        notImpl.remove( extCls );
      }
      notImpl.add( c );
      // generate helpers
      for ( Iterator i = notImpl.iterator(); i.hasNext();  )
      {
        MClass nic = ( MClass ) i.next();
        //print(" /* "+nic.getName()+" */ ");
        if ( g.needGenerateHelper( nic ) )
        {
          print( ", " + getImplHelperJavaType( nic ) );
        }
      }
      println();
      sblock();
      {
        // class body
        generateConstructors();
        for ( Iterator i = notImpl.iterator(); i.hasNext();  )
        {
          MClass nic = ( MClass ) i.next();
          generateStructure( nic );
        }
        // composition support methods
        generateCompositionSupport();
        generateCleanup();
        generateReflective();
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  utility variant of ref method
   *
   * @param  o          calling object
   * @param  thisName   this end name
   * @param  refName    reflective refernce name
   * @param  nullable   true if o can be null
   * @param  composite  Description of Parameter
   * @since             0.0.1
   */
  public void genRefThis( String thisName, String o, boolean composite, String refName, boolean nullable )
  {
    if ( thisName != null || composite )
    {
      if ( nullable )
      {
        sif( o + " != null" );
      }
      {
        if ( thisName != null )
        {
          line( refThis( thisName, o ) );
        }
        if ( composite )
        {
          line( "((ru.novosoft.mdf.impl.MDFElementImpl)" + o + ").mdfSetElementContainer(this,\"" + refName + "\");" );
        }
      }
      if ( nullable )
      {
        eif();
      }
    }
  }


  /**
   *  utility variant of ref method
   *
   * @param  o          calling object
   * @param  nm         this end name
   * @param  refRole    reflective refernce name
   * @param  composite  Description of Parameter
   * @since             0.0.1
   */
  public void genRefThis( String nm, String o, boolean composite, String refRole )
  {
    genRefThis( nm, o, composite, refRole, false );
  }


  /**
   *  utility variant of unref method
   *
   * @param  o          calling object
   * @param  thisName   this end name
   * @param  refName    reflective refernce name
   * @param  nullable   true if o can be null
   * @param  composite  Description of Parameter
   * @since             0.0.1
   */
  public void genUnrefThis( String thisName, String o, boolean composite, String refName, boolean nullable )
  {
    if ( thisName != null || composite )
    {
      if ( nullable )
      {
        sif( o + " != null" );
      }
      {
        if ( thisName != null )
        {
          line( unrefThis( thisName, o ) );
        }
        if ( composite )
        {
          line( "((ru.novosoft.mdf.impl.MDFElementImpl)" + o + ").mdfSetElementContainer(null,null);" );
        }
      }
      if ( nullable )
      {
        eif();
      }
    }
  }


  /**
   *  utility variant of ref method
   *
   * @param  o          calling object
   * @param  nm         this end name
   * @param  refName    reflective reference role
   * @param  composite  Description of Parameter
   * @since             0.0.1
   */
  public void genUnrefThis( String nm, String o, boolean composite, String refName )
  {
    genUnrefThis( nm, o, composite, refName, false );
  }


  /**
   *  get reflective name for opposite association ends
   *
   * @param  oe  opposite end
   * @return     reflective name
   * @since      0.0.1
   */
  String getRefName( MAssociationEnd oe )
  {
    MReference r = getReference( oe );
    if ( r != null )
    {
      return r.getName();
    }
    else
    {
      return getJavaType( ( MAssociation ) oe.getContainer() ) + "." + oe.getName();
    }
  }


  /**
   *  generate reflectiveSetValueAt() method
   *
   * @since    0.0.1
   */
  void generateReflectiveSetValueAt()
  {
    line( "public void mdfSetValueAt(String k, int pos, Object arg)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( setterAt( nm, "pos", convertObjectToExpression( a.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( setterAt( nm, "pos", convertObjectToExpression( oe.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      line( "super.mdfSetValueAt(k,pos,arg);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveRemoveValueAt() method
   *
   * @since    0.0.1
   */
  void generateReflectiveRemoveValueAt()
  {
    line( "public void mdfRemoveValueAt(String k, int pos)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( removerAt( nm, "pos" ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( removerAt( nm, "pos" ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      line( "super.mdfRemoveValueAt(k,pos);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveAddValueAt() method
   *
   * @since    0.0.1
   */
  void generateReflectiveAddValueAt()
  {
    line( "public void mdfAddValueAt(String k, int pos, Object arg)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( adderAt( nm, "pos", convertObjectToExpression( a.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getIsOrdered() )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( adderAt( nm, "pos", convertObjectToExpression( oe.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      line( "super.mdfAddValueAt(k,pos,arg);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveRemoveValue() method
   *
   * @since    0.0.1
   */
  void generateReflectiveRemoveValue()
  {
    line( "public void mdfRemoveValue(String k, Object arg)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( remover( nm, convertObjectToExpression( a.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( remover( nm, convertObjectToExpression( oe.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      line( "super.mdfRemoveValue(k,arg);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveAddValue() method
   *
   * @since    0.0.1
   */
  void generateReflectiveAddValue()
  {
    line( "public void mdfAddValue(String k, Object arg)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( adder( nm, convertObjectToExpression( a.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( adder( nm, convertObjectToExpression( oe.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          eif();
        }
      }
      line( "super.mdfAddValue(k,arg);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveSetValue() method
   *
   * @since    0.0.1
   */
  void generateReflectiveSetValue()
  {
    line( "public void mdfSetValue(String k, Object arg)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        sif( "\"" + nm + "\".equals(k)" );
        {
          MMultiplicityType m = a.getMultiplicity();
          if ( m.getUpper() == 1 )
          {
            line( setter( nm, convertObjectToExpression( a.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          else
          {
            String col;
            if ( m.getIsOrdered() )
            {
              col = list;
            }
            else if ( m.getIsUnique() )
            {
              col = set;
            }
            else
            {
              col = bag;
            }
            line( setter( nm, "(" + col + ")arg" ) + ";" );
            line( "return;" );
          }
        }
        eif();
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        sif( "\"" + rnm + "\".equals(k)" );
        {
          if ( m.getUpper() == 1 )
          {
            line( setter( nm, convertObjectToExpression( oe.getType(), "arg" ) ) + ";" );
            line( "return;" );
          }
          else
          {
            String col;
            if ( m.getIsOrdered() )
            {
              col = list;
            }
            else if ( m.getIsUnique() )
            {
              col = set;
            }
            else
            {
              col = bag;
            }
            line( setter( nm, "(" + col + ")arg" ) + ";" );
            line( "return;" );
          }
        }
        eif();
      }
      line( "super.mdfSetValue(k,arg);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveGetValueAt() method
   *
   * @since    0.0.1
   */
  void generateReflectiveGetValueAt()
  {
    line( "public Object mdfGetValueAt(String k, int pos)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        if ( a.getMultiplicity().getIsOrdered() )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( "return " + convertExpressionToObject( a.getType(), getterAt( nm, "pos" ) ) + ";" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        if ( oe.getMultiplicity().getIsOrdered() )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( "return " + getterAt( nm, "pos" ) + ";" );
          }
          eif();
        }
      }
      line( "return super.mdfGetValueAt(k, pos);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveGetValue() method
   *
   * @since    0.0.1
   */
  void generateReflectiveGetValue()
  {
    line( "public Object mdfGetValue(String k)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        sif( "\"" + nm + "\".equals(k)" );
        {
          if ( a.getMultiplicity().getUpper() == 1 )
          {
            line( "return " + convertExpressionToObject( a.getType(), getter( nm ) ) + ";" );
          }
          else
          {
            line( "return " + getter( nm ) + ";" );
          }
        }
        eif();
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        sif( "\"" + rnm + "\".equals(k)" );
        {
          line( "return " + getter( nm ) + ";" );
        }
        eif();
      }
      line( "return super.mdfGetValue(k);" );
    }
    eblock();
  }


  /**
   *  generate cleanup() method
   *
   * @since    0.0.1
   */
  void generateCleanup()
  {
    line( "protected void cleanup()" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        if ( a.getType() instanceof MClass )
        {
          MMultiplicityType m = a.getMultiplicity();
          if ( m.getUpper() == 1 )
          {
            line( setter( nm, null ) + ";" );
          }
          else
          {
            String col;
            if ( m.getIsOrdered() )
            {
              col = ilist;
            }
            else if ( m.getIsUnique() )
            {
              col = iset;
            }
            else
            {
              col = ibag;
            }
            line( setter( nm, "new " + col + "()" ) + ";" );
          }
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getUpper() == 1 )
        {
          line( setter( nm, "null" ) + ";" );
        }
        else
        {
          String col;
          if ( m.getIsOrdered() )
          {
            col = ilist;
          }
          else if ( m.getIsUnique() )
          {
            col = iset;
          }
          else
          {
            col = ibag;
          }
          line( setter( nm, "new " + col + "()" ) + ";" );
        }
      }
      line( "super.cleanup();" );
    }
    eblock();
  }


  /**
   *  generate reflectiveGetFeatureType() method
   *
   * @since    0.0.1
   */
  void generateReflectiveGetFeatureType()
  {
    line( "public Class mdfGetFeatureType(String k)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        sif( "\"" + nm + "\".equals(k)" );
        {
          MMultiplicityType m = a.getMultiplicity();
          if ( m.getUpper() == 1 )
          {
            line( "return " + getJavaType( a.getType() ) + ".class;" );
          }
          else
          {
            String col;
            if ( m.getIsOrdered() )
            {
              col = list;
            }
            else if ( m.getIsUnique() )
            {
              col = set;
            }
            else
            {
              col = bag;
            }
            line( "return " + col + ".class;" );
          }
        }
        eif();
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        sif( "\"" + rnm + "\".equals(k)" );
        {
          if ( m.getUpper() == 1 )
          {
            line( "return " + getJavaType( oe.getType() ) + ".class;" );
          }
          else
          {
            String col;
            if ( m.getIsOrdered() )
            {
              col = list;
            }
            else if ( m.getIsUnique() )
            {
              col = set;
            }
            else
            {
              col = bag;
            }
            line( "return " + col + ".class;" );
          }
        }
        eif();
      }
      line( "return super.mdfGetFeatureType(k);" );
    }
    eblock();
  }


  /**
   *  generate reflectiveGetFeatureElementType() method
   *
   * @since    0.0.1
   */
  void generateReflectiveGetFeatureElementType()
  {
    line( "public Class mdfGetFeatureElementType(String k)" );
    sblock();
    {
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        MMultiplicityType m = a.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + nm + "\".equals(k)" );
          {
            line( "return " + getJavaType( a.getType() ) + ".class;" );
          }
          eif();
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        String nm = getAssociationEndName( oe );
        String rnm = getRefName( oe );
        MMultiplicityType m = oe.getMultiplicity();
        if ( m.getUpper() != 1 )
        {
          sif( "\"" + rnm + "\".equals(k)" );
          {
            line( "return " + getJavaType( oe.getType() ) + ".class;" );
          }
          eif();
        }
      }
      line( "return super.mdfGetFeatureElementType(k);" );
    }
    eblock();
  }


  /**
   *  generate reflective API
   *
   * @since    0.0.1
   */
  void generateReflective()
  {
    generateReflectiveGetValue();
    println();
    generateReflectiveSetValue();
    println();
    generateReflectiveAddValue();
    println();
    generateReflectiveRemoveValue();
    println();
    generateReflectiveGetValueAt();
    println();
    generateReflectiveSetValueAt();
    println();
    generateReflectiveAddValueAt();
    println();
    generateReflectiveRemoveValueAt();
    println();
    generateReflectiveGetFeatureType();
    println();
    generateReflectiveGetFeatureElementType();
  }


  /**
   *  Generate mdfGetElementContents() method. This method returns all
   *  MDFElements that are owned by this object.
   *
   * @since    0.0.1
   */
  void generateCompositionSupport()
  {
    line( "public Set mdfGetElementContents()" );
    sblock();
    {
      line( "Set ret = super.mdfGetElementContents();" );
      // check all attributes
      for ( Iterator i = allAttributes.iterator(); i.hasNext();  )
      {
        MAttribute a = ( MAttribute ) i.next();
        String nm = a.getName();
        if ( a.getType() instanceof MClass )
        {
          if ( a.getMultiplicity().getUpper() == 1 )
          {
            line( "ret.add(" + getter( nm ) + ");" );
          }
          else
          {
            // more then one element
            line( "ret.addAll(" + getter( nm ) + ");" );
          }
        }
      }
      // check all association ends
      for ( Iterator i = allOtherEnds.iterator(); i.hasNext();  )
      {
        MAssociationEnd oe = ( MAssociationEnd ) i.next();
        MAssociationEnd te = getOppositeEnd( oe );
        String nm = getAssociationEndName( oe );
        if ( te.getAggregation() == MAggregationKind.COMPOSITE )
        {
          if ( oe.getMultiplicity().getUpper() == 1 )
          {
            line( "ret.add(" + getter( nm ) + ");" );
          }
          else
          {
            // more then one element
            line( "ret.addAll(" + getter( nm ) + ");" );
          }
        }
      }
      line( "return ret;" );
    }
    eblock();
  }


  /**
   *  generate attribute
   *
   * @param  c  context
   * @param  a  attribute
   * @since     0.0.1
   */
  void generateAttribute( MClass c, MAttribute a )
  {
    String thisName = null;
    String name = a.getName();
    String refName = name;
    MClassifier type = a.getType();
    boolean composite = ( type instanceof MClass );
    boolean inverseList = false;
    MMultiplicityType m = a.getMultiplicity();
    if ( m.getUpper() == -1 || m.getUpper() > 1 )
    {
      generateCollectionStructure( refName, name, type, composite, m, thisName, inverseList );
    }
    else if ( m.getUpper() == 1 )
    {
      generateRefStructure( refName, name, type, composite, thisName, inverseList );
    }
    else
    {
      throw new RuntimeException( "cannot process: " + m.getUpper() );
    }
  }


  /**
   *  generate AssociationEnd
   *
   * @param  c   context
   * @param  te  this end
   * @param  oe  other end
   * @since      0.0.1
   */
  void generateAssociationEnd( MClass c, MAssociationEnd te, MAssociationEnd oe )
  {
    String thisName = getAssociationEndName( te );
    String name = getAssociationEndName( oe );
    String refName = getRefName( oe );
    MClassifier type = oe.getType();
    boolean composite = te.getAggregation() == MAggregationKind.COMPOSITE;
    boolean inverseList = te.getMultiplicity().getIsOrdered();
    MMultiplicityType m = oe.getMultiplicity();
    if ( m.getUpper() == -1 || m.getUpper() > 1 )
    {
      generateCollectionStructure( refName, name, type, composite, m, thisName, inverseList );
    }
    else if ( m.getUpper() == 1 )
    {
      generateRefStructure( refName, name, type, composite, thisName, inverseList );
    }
    else
    {
      throw new RuntimeException( "cannot process: " + m.getUpper() );
    }
  }


  /**
   *  generate 0..1 or 1..1 structure
   *
   * @param  name         name of structure
   * @param  type         type
   * @param  composite    coposite flag
   * @param  refName      reflective name
   * @param  thisName     name of this end, could be null
   * @param  inverseList  true if opposite role is list (some special generation
   *      in that case)
   * @since               0.0.1
   */
  void generateRefStructure( String refName, String name, MClassifier type, boolean composite, String thisName, boolean inverseList )
  {
    String v = vname( name );
    String ot = getJavaType( type );
    boolean isStruct = ( type instanceof MDataType )
         && ( ( ( MDataType ) type ).getTypeCode() instanceof CorbaTcStruct );
    // public type
    String oti;
    if ( type instanceof MClass )
    {
      oti = getImplHelperJavaType( ( MClass ) type );
    }
    // implementation type
    else
    {
      oti = ot;
    }
    // generate variables
    line( "private " + ot + " " + v + ";" );
    line( "private final static Method " + v + "_setMethod = mdfGetMethod1(" + getImplJavaType( thisClass ) + ".class, \"" + setterName( name ) + "\", " + ot + ".class);" );
    // generate getter
    line( "public final " + ot + " " + getter( name ) );
    sblock();
    {
      line( "checkExists();" );
      line( "return " + v + ";" );
    }
    eblock();
    // setter
    line( "public final void " + setter( name, ot + " __arg" ) );
    smodifier();
    {
      sif( v + " != __arg" );
      {
        if ( inverseList )
        {
          sif( v + " != null" );
          {
            line( "((" + oti + ")" + v + ")." + remover( thisName, "this" ) + ";" );
          }
          eif();
          line( v + " = __arg;" );
          sif( v + " != null" );
          {
            line( "((" + oti + ")" + v + ")." + adder( thisName, "this" ) + ";" );
          }
          eif();
        }
        else
        {
          line( ot + " __saved = " + v + ";" );
          line( v + " = __arg;" );
          if ( isStruct )
          {
            sif( v + " != __arg" );
            {
              line( v + ".mdfFreeze();" );
            }
            eif();
          }
          genUnrefThis( thisName, "((" + oti + ")__saved)", composite, refName, true );
          genRefThis( thisName, "((" + oti + ")__arg)", composite, refName, true );
          line( "logPropertySet(" + v + "_setMethod, __saved, __arg);" );
          line( "firePropertySet(\"" + refName + "\", __saved, __arg);" );
        }
      }
      eif();
    }
    emodifier();
    // ref method
    if ( thisName != null )
    {
      line( "public final void " + ref( name, ot + " __arg" ) );
      sblock();
      {
        sif( v + " != __arg" );
        {
          line( ot + " __saved = " + v + ";" );
          if ( inverseList )
          {
            sif( "__saved != null" );
            {
              line( "((" + oti + ")__saved)." + remover( thisName, "this" ) + ";" );
            }
            eif();
          }
          else
          {
            genUnrefThis( thisName, "((" + oti + ")__saved)", composite, refName, true );
          }
          line( v + " = __arg;" );
          line( "firePropertySet(\"" + refName + "\", __saved, __arg);" );
          genRefThis( null, "((" + oti + ")__arg)", composite, refName, false );
        }
        eif();
      }
      eblock();
      // unref method
      line( "public final void " + unref( name, ot + " __arg" ) );
      sblock();
      {
        line( ot + " __saved = " + v + ";" );
        genUnrefThis( null, "((" + oti + ")__arg)", composite, refName );
        line( v + " = null;" );
        line( "firePropertySet(\"" + refName + "\", __saved, null);" );
      }
      eblock();
    }
  }


  /**
   *  generate 0..N structure (currently limted to attributes)
   *
   * @param  name         name of structure
   * @param  type         type
   * @param  composite    coposite flag
   * @param  refName      Description of Parameter
   * @param  m            multiplicity
   * @param  thisName     name of this end
   * @param  inverseList  true if opposite role is list (some special generation
   *      in that case)
   * @since               0.0.1
   * @todo                primitive list attriburtes and copying in the struct
   *      attributes
   */
  void generateCollectionStructure( String refName, String name, MClassifier type, boolean composite, MMultiplicityType m, String thisName, boolean inverseList )
  {
    String v = vname( name );
    String vc = v + "_ucopy";
    String ot = getJavaType( type );
    String oti;
    if ( type instanceof MClass )
    {
      oti = getImplHelperJavaType( ( MClass ) type );
    }
    // implementation type
    else
    {
      oti = ot;
    }

    final String col;
    // type of collection to use
    final String icol;
    // implementation type to use
    final String ecol;
    // empty collection constant
    final boolean isOrdered = m.getIsOrdered();
    final boolean isUnique = m.getIsUnique();
    if ( isOrdered )
    {
      col = list;
      icol = ilist;
      ecol = "java.util.Collections.EMPTY_LIST";
    }
    else if ( isUnique )
    {
      col = set;
      icol = iset;
      ecol = "java.util.Collections.EMPTY_SET";
    }
    else
    {
      col = bag;
      icol = ibag;
      ecol = "java.util.Collections.EMPTY_LIST";
    }
    // ------------ generate variables ---------------
    line( col + " " + v + " = " + ecol + ";" );
    line( col + " " + vc + " = " + ecol + ";" );
    if ( !inverseList )
    {
      line( "private final static Method " + v + "_setMethod = mdfGetMethod1(" + getImplJavaType( thisClass ) + ".class, \"" + setterName( name ) + "\", " + col + ".class);" );
    }
    if ( isOrdered )
    {
      line( "private final static Method " + v + "_addMethod = mdfGetMethod2(" + getImplJavaType( thisClass ) + ".class, \"" + adderAtName( name ) + "\", int.class, " + ot + ".class);" );
      line( "private final static Method " + v + "_removeMethod = mdfGetMethod1(" + getImplJavaType( thisClass ) + ".class, \"" + removerAtName( name ) + "\", int.class);" );
      line( "private final static Method " + v + "_listSetMethod = mdfGetMethod2(" + getImplJavaType( thisClass ) + ".class, \"" + setterAtName( name ) + "\", int.class, " + ot + ".class);" );
    }
    else if ( !inverseList )
    {
      line( "private final static Method " + v + "_addMethod = mdfGetMethod1(" + getImplJavaType( thisClass ) + ".class, \"" + adderName( name ) + "\", " + ot + ".class);" );
      line( "private final static Method " + v + "_removeMethod = mdfGetMethod1(" + getImplJavaType( thisClass ) + ".class, \"" + removerName( name ) + "\", " + ot + ".class);" );
    }
    // -------------- generate getter ---------------
    line( "public final " + col + " " + getter( name ) );
    sblock();
    line( "checkExists();" );
    sif( "null == " + v + "_ucopy" );
    {
      line( v + "_ucopy = ucopy(" + v + ");" );
    }
    eif();
    line( "return " + v + "_ucopy;" );
    eblock();
    // ------------- setter method ---------
    line( "public final void " + setter( name, col + " __arg" ) );
    smodifier();
    {
      line( "checkExists();" );
      sif( "__arg == null" );
      {
        line( "throw new NullPointerException();" );
      }
      eif();
      if ( inverseList )
      {
        // write impl
        line( bag + " __added = bagdiff(__arg," + v + ");" );
        line( bag + " __removed = bagdiff(" + v + ", __arg);" );
        sforeach( "__removed", oti, "o" );
        {
          line( "o." + remover( thisName, "this" ) + ";" );
        }
        eforeach();
        sforeach( "__added", oti, "o" );
        {
          line( "o." + adder( thisName, "this" ) + ";" );
        }
        eforeach();
      }
      else
      {
        line( "final boolean sendEvent = needEvent();" );
        line( "final boolean logForUndo = needUndo();" );
        line( col + " old = null;" );
        sif( "sendEvent || logForUndo" );
        {
          sline( "old = " );
          print( getter( name ) );
          println( ";" );
        }
        eif();
        line( v + "_ucopy = null;" );
        if ( composite || thisName != null )
        {
          line( bag + " __added = bagdiff(__arg," + v + ");" );
          line( bag + " __removed = bagdiff(" + v + ", __arg);" );
          sforeach( "__removed", oti, "o" );
          {
            genUnrefThis( thisName, "o", composite, refName );
          }
          eforeach();
          sforeach( "__added", oti, "o" );
          {
            genRefThis( thisName, "o", composite, refName );
          }
          eforeach();
        }
        line( v + " = new " + icol + "(__arg);" );
        sif( "logForUndo" );
        {
          line( "logPropertySet(" + v + "_setMethod, old, " + getter( name ) + ");" );
        }
        eif();
        sif( "sendEvent" );
        {
          line( "firePropertySet(\"" + refName + "\", old, " + getter( name ) + ");" );
        }
        eif();
      }
    }
    emodifier();

    // ----------- generate adder for list it will be an posistional adder
    if ( isOrdered )
    {
      line( "public final void " + adderAt( name, "int __pos", ot + " __arg" ) );
    }
    else
    {
      line( "public final void " + adder( name, ot + " __arg" ) );
    }
    smodifier();
    {
      line( "checkExists();" );
      sif( "__arg == null" );
      {
        line( "throw new NullPointerException();" );
      }
      eif();
      if ( inverseList )
      {
        line( "((" + oti + ")__arg)." + adder( thisName, "this" ) + ";" );
      }
      else
      {
        genSaveCollection( v, name, col, icol );
        if ( isOrdered )
        {
          line( v + ".add(__pos, __arg);" );
        }
        else
        {
          line( v + ".add(__arg);" );
        }
        genRefThis( thisName, "((" + oti + ")__arg)", composite, refName );
        if ( isOrdered )
        {
          line( "logItemAddAt(" + v + "_addMethod, " + v + "_removeMethod, __arg, __pos);" );
          sif( "sendEvent" );
          {
            line( "fireItemAddAt(\"" + refName + "\", old, " + getter( name ) + ", __arg, __pos);" );
          }
          eif();
        }
        else
        {
          line( "logItemAdd(" + v + "_addMethod, " + v + "_removeMethod, __arg);" );
          sif( "sendEvent" );
          {
            line( "fireItemAdd(\"" + refName + "\", old, " + getter( name ) + ", __arg);" );
          }
          eif();
        }
      }
    }
    emodifier();
    // ---------- generate remover method

    if ( isOrdered )
    {
      line( "public final void " + removerAt( name, "int __pos" ) );
    }
    else
    {
      line( "public final void " + remover( name, ot + " __arg" ) );
    }
    smodifier();
    {
      line( "checkExists();" );
      if ( isOrdered )
      {
        sif( "__pos < 0 || __pos >= " + v + ".size()" );
        {
          line( "throw new IllegalArgumentException();" );
        }
        eif();
        line( ot + " __arg = (" + ot + ")" + v + ".get(__pos);" );
      }
      else
      {
        sif( "__arg == null" );
        {
          line( "throw new NullPointerException();" );
        }
        eif();
      }
      if ( inverseList )
      {
        line( "((" + oti + ")__arg)." + remover( thisName, "this" ) + ";" );
      }
      else
      {
        genSaveCollection( v, name, col, icol );
        if ( isOrdered )
        {
          line( v + ".remove(__pos);" );
        }
        else
        {
          line( v + ".remove(__arg);" );
        }
        genUnrefThis( thisName, "((" + oti + ")__arg)", composite, refName );
        if ( isOrdered )
        {
          line( "logItemRemoveAt(" + v + "_removeMethod, " + v + "_addMethod, __arg, __pos);" );
          sif( "sendEvent" );
          {
            line( "fireItemRemoveAt(\"" + refName + "\", old, " + getter( name ) + ", __arg, __pos);" );
          }
          eif();
        }
        else
        {
          line( "logItemRemove(" + v + "_removeMethod, " + v + "_addMethod, __arg);" );
          sif( "sendEvent" );
          {
            line( "fireItemRemove(\"" + refName + "\", old, " + getter( name ) + ", __arg);" );
          }
          eif();
        }
      }
    }
    emodifier();
    if ( isOrdered )
    {
      // ---- special adder for the list
      line( "public final void " + adder( name, ot + " __arg" ) );
      sblock();
      {
        line( adderAt( name, v + ".size()", "__arg" ) + ";" );

      }
      eblock();
      // ---- special remover for the list
      line( "public final void " + remover( name, ot + " __arg" ) );
      sblock();
      {
        sif( "__arg == null" );
        {
          line( "throw new NullPointerException();" );
        }
        eif();
        line( "int __pos = " + v + ".indexOf(__arg);" );
        line( removerAt( name, "__pos" ) + ";" );
      }
      eblock();
      // ----------- positional getter
      line( "public final " + ot + " " + getterAt( name, "int __pos" ) );
      sblock();
      {
        line( "checkExists();" );
        line( "return (" + ot + ")" + v + ".get(__pos);" );
      }
      eblock();
      // ------------ positional setter
      line( "public final void " + setterAt( name, "int __pos", ot + " __arg" ) );
      smodifier();
      {
        line( "checkExists();" );
        sif( "__arg == null" );
        {
          line( "throw new NullPointerException();" );
        }
        eif();
        genSaveCollection( v, name, col, icol );
        line( oti + " __old = (" + oti + ")" + v + ".get(__pos);" );
        line( v + ".set(__pos, __arg);" );
        genUnrefThis( thisName, "((" + oti + ")__old)", composite, refName );
        genRefThis( thisName, "((" + oti + ")__arg)", composite, refName );
        line( "logItemSetAt(" + v + "_listSetMethod, __old, __arg, __pos);" );
        sif( "sendEvent" );
        {
          line( "fireItemSetAt(\"" + refName + "\", old, " + getter( name ) + ", __old, __arg, __pos);" );
        }
        eif();
      }
      emodifier();
    }
    else
    {
      if ( thisName != null )
      {
        // generate ref/unref
        generateSetRefUnref( name, refName, ot, oti, v, composite );
      }
    }
  }


  /**
   *  Generator for set role ref/unref
   *
   * @param  name       name of role
   * @param  refName    reflective name of role
   * @param  ot         type of role
   * @param  oti        implementation type of role
   * @param  v          varibale name
   * @param  composite  composite flag
   * @since             0.0.1
   */
  void generateSetRefUnref( String name, String refName, String ot, String oti, String v, boolean composite )
  {
    String col = set;
    String icol = iset;
    // generate ref
    line( "public final void " + ref( name, ot + " __arg" ) );
    sblock();
    {
      genSaveCollection( v, name, col, icol );
      line( v + ".add(__arg);" );
      sif( "sendEvent" );
      {
        line( "fireItemAdd(\"" + refName + "\", old, " + getter( name ) + ", __arg);" );
      }
      eif();
      genRefThis( null, "((" + oti + ")__arg)", composite, refName );
    }
    eblock();
    // generate unref
    line( "public final void " + unref( name, ot + " __arg" ) );
    sblock();
    {
      genSaveCollection( v, name, col, icol );
      line( v + ".remove(__arg);" );
      sif( "sendEvent" );
      {
        line( "fireItemRemove(\"" + refName + "\", old, " + getter( name ) + ", __arg);" );
      }
      eif();
      genUnrefThis( null, "((" + oti + ")__arg)", composite, refName );
    }
    eblock();
  }


  /**
   *  generated structure for slice of the class
   *
   * @param  c  class to implement
   * @since     0.0.1
   */
  void generateStructure( MClass c )
  {
    line( "// implmenting: " + getJavaType( c ) );
    Collection tes = getElementsByType( c );
    for ( Iterator i = tes.iterator(); i.hasNext();  )
    {
      MTypedElement ty = ( MTypedElement ) i.next();
      if ( ty instanceof MAssociationEnd )
      {
        MAssociationEnd te = ( MAssociationEnd ) ty;
        MAssociationEnd oe = getOppositeEnd( te );
        if ( !( ( MAssociation ) te.getContainer() ).getIsDerived() )
        {
          generateAssociationEnd( c, te, oe );
          allOtherEnds.add( oe );
        }
      }
    }
    for ( Iterator i = c.getContents().iterator(); i.hasNext();  )
    {
      MModelElement m = ( MModelElement ) i.next();
      if ( m instanceof MAttribute )
      {
        if ( !( ( MAttribute ) m ).getIsDerived() )
        {
          generateAttribute( c, ( MAttribute ) m );
          allAttributes.add( m );
        }
      }
    }
  }


  /**
   *  generate constructors for the class
   *
   * @since    0.0.1
   */
  void generateConstructors()
  {
    sline( "public " );
    print( getImplName( getGenerator(), thisClass.getName() ) );
    println( "(ru.novosoft.mdf.impl.MDFRepositoryImpl r)" );
    sblock();
    {
      line( "super(r);" );
    }
    eblock();
    line( "public Class mdfGetInterfaceClass()" );
    sblock();
    {
      line( "return " + getJavaType( thisClass ) + ".class;" );
    }
    eblock();
  }


  /**
   *  generate code that saves collections and checks if events are needed
   *
   * @param  v     variable that hold collection
   * @param  name  name of reference
   * @param  col   collection type
   * @param  icol  implemantation type
   * @since        0.0.1
   */
  void genSaveCollection( String v, String name, String col, String icol )
  {
    line( "final boolean sendEvent = needEvent();" );
    line( col + " old = null;" );
    sif( "sendEvent" );
    {
      sline( "old = " );
      print( getter( name ) );
      println( ";" );
    }
    eif();
    sif( "null != " + v + "_ucopy" );
    {
      //line(v + " = (" + list + ")((" + ilist + ")" + v + ").clone();");
      line( v + " = new " + icol + "(" + v + ");" );
      line( v + "_ucopy = null;" );
    }
    eif();
  }


  /**
   *  start of mofier method. every method that contains modifications to the
   *  object should start writing with this method
   *
   * @since    0.0.1
   */
  void smodifier()
  {
    sblock();
    line( "operationStarted();" );
    line( "try" );
    sblock();
  }


  /**
   *  closing section started by smodifier
   *
   * @since    0.0.1
   */
  void emodifier()
  {
    eblock();
    line( "finally" );
    sblock();
    line( "operationFinished();" );
    eblock();
    eblock();
  }


  /**
   *  convert epression to the object
   *
   * @param  p_cls         expression type
   * @param  p_expression  expression text
   * @return               expression that could be casted to java lang object
   * @since                0.0.1
   */
  String convertExpressionToObject( MClassifier p_cls, String p_expression )
  {
    if ( p_cls instanceof MDataType )
    {
      MDataType dt = ( MDataType ) p_cls;
      CorbaTypeCode tc = dt.getTypeCode();
      while ( tc instanceof CorbaTcAlias )
      {
        tc = ( ( CorbaTcAlias ) tc ).getType();
      }
      if ( tc instanceof CorbaTcStruct ||
          tc instanceof CorbaTcEnum ||
          tc instanceof CorbaTcString ||
          tc instanceof CorbaTcAny ||
          tc instanceof CorbaTcTypeCode )
      {
        return p_expression;
      }
      else if ( tc instanceof CorbaTcLong )
      {
        return "Integer.valueOf(" + p_expression + ")";
      }
      else if ( tc instanceof CorbaTcBoolean )
      {
        return "Boolean.valueOf(" + p_expression + ")";
      }
      else
      {
        throw new RuntimeException( "Unknown typecode: " + tc );
      }
    }
    else if ( p_cls instanceof MClass )
    {
      return p_expression;
    }
    else
    {
      throw new RuntimeException( "Unknown type: " + p_cls );
    }
  }


  /**
   *  convert epression to the object
   *
   * @param  p_cls         expression type
   * @param  p_expression  expression text
   * @return               expression that could be casted to java lang object
   * @since                0.0.1
   */
  String convertObjectToExpression( MClassifier p_cls, String p_expression )
  {
    String ty = getJavaType( p_cls );
    if ( p_cls instanceof MDataType )
    {
      MDataType dt = ( MDataType ) p_cls;
      CorbaTypeCode tc = dt.getTypeCode();
      while ( tc instanceof CorbaTcAlias )
      {
        tc = ( ( CorbaTcAlias ) tc ).getType();
      }
      if ( tc instanceof CorbaTcStruct ||
          tc instanceof CorbaTcEnum ||
          tc instanceof CorbaTcString ||
          tc instanceof CorbaTcAny ||
          tc instanceof CorbaTcTypeCode )
      {
        return "((" + ty + ")" + p_expression + ")";
      }
      else if ( tc instanceof CorbaTcLong )
      {
        return "(((Integer)(" + p_expression + ")).intValue())";
      }
      else if ( tc instanceof CorbaTcBoolean )
      {
        return "(((Boolean)(" + p_expression + ")).booleanValue())";
      }
      else
      {
        throw new RuntimeException( "Unknown typecode: " + tc );
      }
    }
    else if ( p_cls instanceof MClass )
    {
      return "((" + ty + ")" + p_expression + ")";
    }
    else
    {
      throw new RuntimeException( "Unknown type: " + p_cls );
    }
  }
}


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
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.mof.MOF;
import ru.novosoft.mdf.mof.model.MAggregationKind;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MAttribute;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MClassifier;
import ru.novosoft.mdf.mof.model.MDataType;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MMultiplicityType;
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MStructuralFeature;
import ru.novosoft.mdf.xmi.corba.CorbaTcAlias;
import ru.novosoft.mdf.xmi.corba.CorbaTcAny;
import ru.novosoft.mdf.xmi.corba.CorbaTcBoolean;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcField;
import ru.novosoft.mdf.xmi.corba.CorbaTcLong;
import ru.novosoft.mdf.xmi.corba.CorbaTcString;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;
import ru.novosoft.mdf.xmi.corba.CorbaTcTypeCode;
import ru.novosoft.mdf.xmi.corba.CorbaTypeCode;

/**
 *  Generator for XMI Reader that is based on JDOM
 *
 * @author    const
 * @since     0.0.1
 */
public class GenMMImplXMIReader extends GenMMImplWriter
{

  /**
   *  Set of used namespaces.
   *
   * @since    0.0.1
   */
  Set<String> usedNamespaces = new HashSet<>();

  /**
   *  Set of used structs.
   *
   * @since    0.0.1
   */
  Set<MDataType> usedStructs = new HashSet<>();

  /**
   *  set of allowed references
   *
   * @since    0.0.1
   */
  Set<MReference> allowedReferences = new HashSet<>();

  /**
   *  set of refenceless associations
   *
   * @since    0.0.2
   */
  Set<MAssociation> referencelessAssociations = new HashSet<>();


  /**
   *  Constructor for the GenMMImplXMIReader object
   *
   * @param  g                generator
   * @param  r                repository
   * @exception  IOException  IO exception
   * @since                   0.0.1
   */
  GenMMImplXMIReader( GenMM g, MDFRepository r ) throws IOException
  {
    super( g, g.getProperty( "impl.repository.package" ), g.getProperty( "impl.repository.name" ) + "XMIReader.java" );
    String nm = g.getProperty( "impl.repository.name" ) + "XMIReader";
    try
    {
      prolog();
      line( "package " + g.getProperty( "impl.repository.package" ) + ";" );
      line( "import ru.novosoft.mdf.impl.*;" );
      line( "import ru.novosoft.mdf.xmi.*;" );
      line( "import ru.novosoft.mdf.*;" );
      line( "import org.jdom.*;" );
      line( "import java.util.*;" );
      println();
      line( "public final class " + nm + " extends ru.novosoft.mdf.impl.XMI11ReaderJDOM" );
      sblock();
      {
        line( "public " + nm + "()" );
        sblock();
        {
        }
        eblock();
        println();
        prepareReferences();
        generateRefencelessAssoiciations();
        generateProcessElementContent();
        generateCreateElement();
        generateUsedNamespaces();
        generateUsedStructs();
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  Generate reader for associations w/o references. They will go on top level
   *  in XMI content element.
   *
   * @since    0.0.2
   */
  public void generateRefencelessAssoiciations()
  {
    for ( MAssociation a : referencelessAssociations )
    {
      line( getJavaType( a ) + " assoc_" + getJavaType( a ).replace( '.', '_' ) + ";" );
    }
    line( "protected void processAssociation( Element e )" );
    sblock();
    {
      line( "Namespace ns = e.getNamespace();" );
      line( "String nm = e.getName();" );
      for ( MAssociation a : referencelessAssociations )
      {
        String aty = getJavaType( a );
        String vnm = "assoc_" + aty.replace( '.', '_' );
        String ns = getXMINamespace( a ) + "_NAMESPACE";
        String enm = "\"" + a.getName() + "\"";
        sif( "nm.equals(" + enm + ") && ns.equals(" + ns + ")" );
        {
          sif( vnm + " == null" );
          {
            line( vnm + " = (" + aty + ")repository.getMetaObject(" + aty + ".class);" );
          }
          eif();
          MAssociationEnd aes[] = MOF.getAssociationEnds( a );
          MAssociationEnd ae1 = aes[0];
          MAssociationEnd ae2 = aes[1];
          String method = ( ae2.getMultiplicity().getUpper() == 1 ) ?
              setterName( ae2.getName() ) :
              adderName( ae2.getName() );
          String ty1 = getJavaType( ae1.getType() );
          String ty2 = getJavaType( ae2.getType() );
          String gt1 = "(" + ty1 + ")processReference(e," + ns + "," + enm + ",\"" + ae1.getName() + "\")";
          String gt2 = "(" + ty2 + ")processReference(e," + ns + "," + enm + ",\"" + ae2.getName() + "\")";
          line( vnm + "." + method + "(" + gt1 + "," + gt2 + ");" );
          line( "return;" );
        }
        eif();
      }
      line( "throw new RuntimeException(\"Unknown xml element: \" + e);" );
    }
    eblock();
  }


  /**
   *  generate method "Element createElement( MDFElement e )"
   *
   * @since    0.0.1
   */
  public void generateCreateElement()
  {
    println();
    line( "protected MDFElement createMDFElement( Element e )" );
    sblock();
    {
      line( "Namespace ns = e.getNamespace();" );
      line( "String nm = e.getName();" );
      for ( MClass cl : getGenerator().getAllClasses() )
      {
        if ( !cl.getIsAbstract() )
        {
          sif( "nm.equals(\"" + cl.getName() + "\") && ns.equals(" + getXMINamespace( cl ) + "_NAMESPACE)" );
          {
            line( "return repository.create(" + getJavaType( cl ) + ".class);" );
          }
          eif();
        }
      }
      line( "return null;" );
    }
    eblock();
  }


  /**
   *  Get XMI namspace id for model element.
   *
   * @param  cl  model element (class or association)
   * @return     id for XMI namspace
   * @since      0.0.1
   */
  String getXMINamespace( MModelElement cl )
  {
    String rc = ( String ) getTagValue( cl, "org.omg.xmi.namespace" );
    if ( rc != null )
    {
      usedNamespaces.add( rc );
      return rc;
    }
    if ( cl.getContainer() != null )
    {
      return getXMINamespace( cl.getContainer() );
    }
    throw new RuntimeException( "Model is possibly incomplete, " +
        "no namespace for package: " + cl.getContainer().getName() );
  }


  /**
   *  Prepare refernces for generation
   *
   * @since    0.0.1
   */
  void prepareReferences()
  {
    for ( MAssociation a : getGenerator().getAllAssociations() )
    {
      if ( a.getIsDerived() )
      {
        continue;
      }
      // find two ends
      MAssociationEnd ae1 = null;
      MAssociationEnd ae2 = null;
      for ( Iterator<MDFElement> i = a.getContents().iterator(); i.hasNext(); )
      {
        MDFElement e = i.next();
        if ( e instanceof MAssociationEnd )
        {
          if ( ae1 == null )
          {
            ae1 = ( MAssociationEnd ) e;
            continue;
          }
          if ( ae2 == null )
          {
            ae2 = ( MAssociationEnd ) e;
            break;
          }
        }
      }
      MReference r1 = getReference( ae1 );
      MReference r2 = getReference( ae2 );
      MReference r = null;
      if ( r1 == null && r2 == null )
      {
        referencelessAssociations.add( a );
        continue;
      }
      if ( r1 != null && r2 == null )
      {
        allowedReferences.add( r1 );
        continue;
      }
      else if ( r2 != null && r1 == null )
      {
        allowedReferences.add( r2 );
        continue;
      }
      if ( ae1.getAggregation() == MAggregationKind.COMPOSITE )
      {
        allowedReferences.add( r2 );
        continue;
      }
      if ( ae2.getAggregation() == MAggregationKind.COMPOSITE )
      {
        allowedReferences.add( r1 );
        continue;
      }
      MMultiplicityType m1 = r1.getMultiplicity();
      MMultiplicityType m2 = r2.getMultiplicity();
      if ( m1.getIsOrdered() )
      {
        allowedReferences.add( r1 );
        continue;
      }
      if ( m2.getIsOrdered() )
      {
        allowedReferences.add( r2 );
        continue;
      }
      // it is not important, save any
      allowedReferences.add( r2 );
    }
  }


  /**
   *  Generate structures that were used in this XMIReader. This method of
   *  generation exploits the fact that structures do not support inheritance so
   *  only one method could be matched for any given value.
   *
   * @since    0.0.1
   */
  void generateUsedStructs()
  {
    for ( MDataType dt : usedStructs )
    {
      String xmiNS = getXMINamespace( dt ) + "_NAMESPACE";
      String qnm = "\"" + dt.getName() + "\"";
      CorbaTcStruct tc = ( CorbaTcStruct ) dt.getTypeCode();
      line( "protected " + getJavaType( dt ) + " processStruct( Element e, Namespace ns, String className, String name, " + getJavaType( dt ) + " arg)" );
      sblock();
      {
        line( "Element f = getFieldElement(e,ns, className, name);" );
        sif( "f != null" );
        {
          line( "java.util.List fs = f.getChildren();" );
          sif( "fs.size() == 1 && " +
              "((Element)fs.get(0)).getNamespace().equals(" + xmiNS + ") && " +
              "((Element)fs.get(0)).getName().equals(" + qnm + ")" );
          {
            line( "Element fs0 = (Element)fs.get(0);" );
            for ( Iterator<CorbaTcField> j = tc.getFields().iterator(); j.hasNext();  )
            {
              CorbaTcField f = j.next();
              String t;
              if ( f.getType() instanceof CorbaTcLong )
              {
                t = "Int";
              }
              else if ( f.getType() instanceof CorbaTcBoolean )
              {
                t = "Boolean";
              }
              else
              {
                throw new RuntimeException( "Unsupported typecode: " + f.getType() );
              }
              line( "arg." + setter( f.getName(), "process" + t +
                  "(fs0, " + xmiNS + ", " + qnm + ", \"" + f.getName() + "\" )" ) + ";" );
            }
          }
          pelse();
          {
            int c = 0;
            for ( Iterator<CorbaTcField> j = tc.getFields().iterator(); j.hasNext();  )
            {
              CorbaTcField f = j.next();
              String t;
              if ( f.getType() instanceof CorbaTcLong )
              {
                t = "Int";
              }
              else if ( f.getType() instanceof CorbaTcBoolean )
              {
                t = "Boolean";
              }
              else
              {
                throw new RuntimeException( "Unsupported typecode: " + f.getType() );
              }
              line( "arg." + setter( f.getName(), "processXmiField" + t + "( (Element)fs.get(" + c + ") )" ) + ";" );
              c++;
            }
          }
          eif();
        }
        eif();
        line( "return arg;" );
      }
      eblock();
    }
  }


  /**
   *  Generate used namespaces.
   *
   * @since    0.0.1
   */
  void generateUsedNamespaces()
  {
    for ( Iterator<String> i = usedNamespaces.iterator(); i.hasNext();  )
    {
      String pfx = i.next();
      String ns = getGenerator().getProperty( "impl.xmi.namespace.map." + pfx );
      line( "public static final Namespace " + pfx + "_NAMESPACE = Namespace.getNamespace(\""
           + pfx + "\", \"" + ns + "\" );" );
    }
  }


  /**
   *  Generate getter for value form JDOM
   *
   * @param  sf  structural feature
   * @param  cl  generation context
   * @return     Description of the Returned Value
   * @since      0.0.1
   */
  private String generateJDOMGetter( MClassifier cl, MStructuralFeature sf )
  {
    final boolean isClass = ( sf.getType() instanceof MClass );
    String sargs = "xe," + getXMINamespace( cl ) + "_NAMESPACE, \""
         + cl.getName() + "\", \"" + sf.getName() + "\"";
    final String sft = getJavaType( sf.getType() );
    boolean composite;
    if ( sf instanceof MReference r )
    {
      MAssociationEnd oe = getOppositeEnd( r.getReferencedEnd() );
      if ( !allowedReferences.contains( r ) )
      {
        return null;
      }
      composite = oe.getAggregation() == MAggregationKind.COMPOSITE;
    }
    else if ( sf instanceof MAttribute a)
    {
      if ( a.getIsDerived() )
      {
        return null;
      }
      composite = isClass;
    }
    else
    {
      return null;
    }
    final MMultiplicityType m = sf.getMultiplicity();
    final boolean isCol = sf.getMultiplicity().getUpper() != 1;
    String ccol = null;// collection to cast to
    String ncol = null;// new collection expression
    if ( isCol )
    {
      if ( m.getIsOrdered() )
      {
        ccol = "java.util.List";
        ncol = "new java.util.ArrayList()";
      }
      else if ( m.getIsUnique() )
      {
        ccol = "java.util.Set";
        ncol = "new java.util.HashSet()";
      }
      else
      {
        ccol = "java.util.Collection";
        ncol = "new java.util.ArrayList()";
      }
      sargs = sargs + ", " + ncol;
    }
    if ( composite )
    {
      return isCol ? "(" + ccol + ")processOwnedElements(" + sargs + ")"
           : "(" + sft + ")processOwnedElement(" + sargs + ")";
    }
    else if ( isClass )
    {
      return isCol ? "(" + ccol + ")processReferenceList(" + sargs + ")"
           : "(" + sft + ")processReference(" + sargs + ")";
    }
    else
    {
      MDataType dt = ( MDataType ) sf.getType();
      CorbaTypeCode tc = dt.getTypeCode();
      while ( tc instanceof CorbaTcAlias )
      {
        tc = tc.getType();
      }
      if ( isCol )
      {
        if ( tc instanceof CorbaTcAny )
        {
          return "(" + ccol + ")processAnyCollection(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcString )
        {
          return "(" + ccol + ")processStringCollection(" + sargs + ")";
        }
        else
        {
          throw new RuntimeException( "do not know how to handle collecion of " + tc );
        }
      }
      else
      {
        if ( tc instanceof CorbaTcAny )
        {
          return "processAny(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcString )
        {
          return "processString(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcBoolean )
        {
          return "processBoolean(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcLong )
        {
          return "processInt(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcTypeCode )
        {
          return "processTypeCode(" + sargs + ")";
        }
        else if ( tc instanceof CorbaTcEnum )
        {
          return sft + ".forName(processEnum(" + sargs + "))";
        }
        else if ( tc instanceof CorbaTcStruct )
        {
          usedStructs.add( dt );
          return "processStruct(" + sargs + ", new " + sft + "())";
        }
      }
    }
    throw new RuntimeException( "do not know how to handle " + sft );
  }


  /**
   *  generate method "void processElementContent( MDFElement me, Element xe )"
   *
   * @since    0.0.1
   */
  private void generateProcessElementContent()
  {
    println();
    line( "protected void processElementContent( MDFElement me, Element xe )" );
    sblock();
    {
      for ( MClass cl : getGenerator().getAllClasses() )
      {
        String jt = getJavaType( cl );
        sif( "me instanceof " + jt );
        {
          for ( Iterator<MDFElement> i = cl.getContents().iterator(); i.hasNext(); )
          {
            MDFElement o = i.next();
            if ( o instanceof MStructuralFeature sf )
            {
              String v = generateJDOMGetter( cl, sf );
              if ( v != null )
              {
                line( "((" + jt + ")me)." + setter( sf.getName(), v ) + ";" );
              }
            }
          }
        }
        eif();
      }
    }
    eblock();
  }

}


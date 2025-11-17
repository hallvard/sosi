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
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MStructuralFeature;
import ru.novosoft.mdf.xmi.corba.CorbaTcAlias;
import ru.novosoft.mdf.xmi.corba.CorbaTcAny;
import ru.novosoft.mdf.xmi.corba.CorbaTcBoolean;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnumLabel;
import ru.novosoft.mdf.xmi.corba.CorbaTcField;
import ru.novosoft.mdf.xmi.corba.CorbaTcLong;
import ru.novosoft.mdf.xmi.corba.CorbaTcString;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;
import ru.novosoft.mdf.xmi.corba.CorbaTcTypeCode;
import ru.novosoft.mdf.xmi.corba.CorbaTypeCode;

/**
 *  Generator for XMI Writer that is based on JDOM
 *
 * @author    const
 * @since     0.0.1
 */
public class GenMMImplXMIWriter extends GenMMImplWriter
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
   *  set of tracked classes for associations w/o references
   *
   * @since    0.0.2
   */
  Set<MClassifier> trackedClasses = new HashSet<>();


  /**
   *  Constructor for the GenMMImplXMIWriter object
   *
   * @param  g                generator
   * @param  r                repository
   * @exception  IOException  IO exception
   * @since                   0.0.1
   */
  GenMMImplXMIWriter( GenMM g, MDFRepository r ) throws IOException
  {
    super( g, g.getProperty( "impl.repository.package" ), g.getProperty( "impl.repository.name" ) + "XMIWriter.java" );
    String nm = g.getProperty( "impl.repository.name" ) + "XMIWriter";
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
      line( "public final class " + nm + " extends ru.novosoft.mdf.impl.XMI11WriterJDOM" );
      sblock();
      {
        line( "public " + nm + "()" );
        sblock();
        {
        }
        eblock();
        println();
        generateCreateElement();
        generateAssociations();
        generateGetValueForEnum();
        generateProcessElementContent();
        generateUsedNamespaces();
        generateUsedStructs();
        generateFillXMIHeader();
      }
      eblock();
    }
    finally
    {
      close();
    }
  }


  /**
   *  generate method "Element createElement( MDFElement e )"
   *
   * @since    0.0.1
   */
  public void generateCreateElement()
  {
    println();
    line( "protected Element createElement( MDFElement e )" );
    sblock();
    {
      line( "Class cls = e.mdfGetInterfaceClass();" );
      for ( MClass cl : getGenerator().getAllClasses() )
      {
        if ( !cl.getIsAbstract() )
        {
          sif( "cls == " + getJavaType( cl ) + ".class" );
          {
            line( "return new Element(\"" + cl.getName() + "\"," + getXMINamespace( cl ) + "_NAMESPACE);" );
          }
          eif();
        }
      }
      line( "throw new RuntimeException(\"Unknow class: \" + cls.getName());" );
    }
    eblock();
  }


  /**
   *  generate method "String getValueForEnum( Object val )"
   *
   * @since    0.0.1
   */
  public void generateGetValueForEnum()
  {
    println();
    line( "protected String getValueForEnum( Object val )" );
    sblock();
    {
      for ( MDataType cl : getGenerator().getAllDataTypes() )
      {
        if ( cl.getTypeCode() instanceof CorbaTcEnum cte )
        {
          for ( CorbaTcEnumLabel l : cte.getLabels() )
          {
            String lnm = unprefixEnumLabel( cl, l );
            sif( "val == " + getJavaType( cl ) + "." + GenMMEnum.convertEnumValue( lnm ) );
            {
              line( "return \"" + lnm + "\";" );
            }
            eif();
          }
        }
      }
      line( "throw new RuntimeException(\"Enumeration constant: \" + val);" );
    }
    eblock();
  }


  /**
   *  generate method "void processElementContent( MDFElement me, Element xe )"
   *
   * @since    0.0.1
   */
  public void generateProcessElementContent()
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
          if ( trackedClasses.contains( cl ) )
          {
            line( getExtentName( cl ) + ".add(me);" );
          }
          for ( Iterator<MDFElement> i = cl.getContents().iterator(); i.hasNext(); )
          {
            MDFElement o = i.next();
            if ( o instanceof MStructuralFeature sf )
            {
              final boolean isClass = ( sf.getType() instanceof MClass );
              boolean composite;
              if ( o instanceof MReference r )
              {
                MAssociationEnd oe = getOppositeEnd( r.getReferencedEnd() );
                if ( ( ( MAssociation ) oe.getContainer() ).getIsDerived() )
                {
                  continue;
                }
                composite = oe.getAggregation() == MAggregationKind.COMPOSITE;
              }
              else if ( o instanceof MAttribute a )
              {
                if ( a.getIsDerived() )
                {
                  continue;
                }
                composite = isClass;
              }
              else
              {
                continue;
              }
              final boolean isCol = sf.getMultiplicity().getUpper() != 1;
              String pm;
              if ( composite )
              {
                pm = isCol ? "processOwnedElements" : "processOwnedElement";
              }
              else if ( isClass )
              {
                pm = isCol ? "processReferenceList" : "processReference";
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
                    pm = "processAnyCollection";
                  }
                  else if ( tc instanceof CorbaTcString )
                  {
                    pm = "processStringCollection";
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
                    pm = "processAny";
                  }
                  else if ( tc instanceof CorbaTcString )
                  {
                    pm = "processString";
                  }
                  else if ( tc instanceof CorbaTcBoolean )
                  {
                    pm = "processBoolean";
                  }
                  else if ( tc instanceof CorbaTcLong )
                  {
                    pm = "processInt";
                  }
                  else if ( tc instanceof CorbaTcTypeCode )
                  {
                    pm = "processTypeCode";
                  }
                  else if ( tc instanceof CorbaTcEnum )
                  {
                    pm = "processEnum";
                  }
                  else if ( tc instanceof CorbaTcStruct )
                  {
                    pm = "processStruct";
                    usedStructs.add( dt );
                  }
                  else
                  {
                    throw new RuntimeException( "do not know how to handle " + tc );
                  }
                }
              }
              line( pm + "(xe," + getXMINamespace( cl ) + "_NAMESPACE, \"" + cl.getName() + "\", \"" + sf.getName() + "\", ((" + jt + ")me)." + getter( sf.getName() ) + " );" );
            }
          }
        }
        eif();
      }
    }
    eblock();
  }


  /**
   *  Gets the ExtentName attribute of the GenMMImplXMIWriter object
   *
   * @param  cls  Description of Parameter
   * @return      The ExtentName value
   * @since       0.0.2
   */
  String getExtentName( MClassifier cls )
  {
    return "extent_" + getJavaType( cls ).replace( '.', '_' );
  }


  /**
   *  Get XMI namspace id for class.
   *
   * @param  cl  Description of Parameter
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
   *  generate processAssociation method.
   *
   * @since    0.0.2
   */
  void generateAssociations()
  {
    // find associations
    Set<MAssociation> allAssoc = getGenerator().getAllAssociations();
    HashSet<MAssociationEnd> nrAes = new HashSet<>();
    HashSet<MAssociationEnd> ceAes = new HashSet<>();
    for ( MAssociation a : allAssoc )
    {
      if ( a.getIsDerived() )
      {
        continue;
      }
      MAssociationEnd aes[] = MOF.getAssociationEnds( a );
      MAssociationEnd ae1 = aes[0];
      MAssociationEnd ae2 = aes[1];
      MReference r1 = MOF.getReferent( ae1 );
      MReference r2 = MOF.getReferent( ae2 );
      if ( r1 == null && r2 == null )
      {
        MAssociationEnd pe = null;// preferend end
        if ( MOF.isOrdered( ae1 ) )
        {
          pe = ae1;
        }
        else if ( MOF.isOrdered( ae2 ) )
        {
          pe = ae2;
        }
        else if ( MOF.isComposite( ae1 ) )
        {
          pe = ae2;
        }
        else if ( MOF.isComposite( ae2 ) )
        {
          pe = ae1;
        }
        else
        {// any end will work
          pe = ae1;
        }
        nrAes.add( pe );
        MAssociationEnd oe = MOF.getOppositeEnd( pe );
        if ( !trackedClasses.contains( oe.getType() ) )
        {
          trackedClasses.add( oe.getType() );
          line( "Set " + getExtentName( oe.getType() ) + " = new HashSet();" );
        }
      }
      else if ( MOF.isComposite( ae1 ) && r2 == null
           || MOF.isComposite( ae2 ) && r1 == null )
      {
        MAssociationEnd ce = MOF.isComposite( ae1 ) ? ae1 : ae2;
        MAssociationEnd oe = MOF.getOppositeEnd( ce );
        if ( !trackedClasses.contains( ce.getType() ) )
        {
          trackedClasses.add( ce.getType() );
          line( "Set " + getExtentName( ce.getType() ) + " = new HashSet();" );
        }
        ceAes.add( ce );
      }
    }
    // generate method write associations
    line( "protected void processAssociations( Element xc )" );
    sblock();
    {
      // process composite associations w/o reference from composite end
      for ( MAssociationEnd ce : ceAes )
      {
        MAssociationEnd oe = MOF.getOppositeEnd( ce );
        MClassifier cty = ce.getType();
        MClassifier oty = oe.getType();
        MAssociation a = ( MAssociation ) ce.getContainer();
        String aty = getJavaType( a );
        String vnm = "assoc_" + aty.replace( '.', '_' );
        String cgt = vnm + "." + getterName( oe.getName() ) + "(obj)";
        sblock();
        {
          line( aty + " " + vnm + " = (" + aty + ")repository.getMetaObject(" + aty + ".class);" );
          sforeach( getExtentName( cty ), getJavaType( cty ), "obj" );
          {
            if ( oe.getMultiplicity().getUpper() == 1 )
            {
              line( getJavaType( oty ) + " m  = " + cgt + ";" );
              sif( "m != null" );
              {
                line( "xc.addContent(processElement(m));" );
              }
              eif();
            }
            else
            {
              line( "processOwnedElements(xc, " + cgt + ");" );
            }
          }
          eforeach();
        }
        eblock();
      }
      // process associations w/o references
      for ( MAssociationEnd pe : nrAes )
      {
        MAssociationEnd oe = MOF.getOppositeEnd( pe );
        MClassifier pty = pe.getType();
        MClassifier oty = oe.getType();
        MAssociation a = ( MAssociation ) pe.getContainer();
        String aty = getJavaType( a );
        String vnm = "assoc_" + aty.replace( '.', '_' );
        String ns = getXMINamespace( a ) + "_NAMESPACE";
        String enm = "\"" + a.getName() + "\"";
        String pgt = vnm + "." + getterName( pe.getName() ) + "(obj)";
        String pnm = "\"" + pe.getName() + "\"";
        String onm = "\"" + oe.getName() + "\"";
        sblock();
        {
          line( aty + " " + vnm + " = (" + aty + ")repository.getMetaObject(" + aty + ".class);" );
          sforeach( getExtentName( oty ), getJavaType( oty ), "obj" );
          {
            if ( pe.getMultiplicity().getUpper() == 1 )
            {
              line( "Element e = new Element(" + enm + "," + ns + ");" );
              line( "processReference(e," + ns + "," + enm + "," + onm + ", obj);" );
              line( "processReference(e," + ns + "," + enm + "," + pnm + ", " + pgt + ");" );
              line( "xc.addContent(e);" );
            }
            else
            {
              sforeach( pgt, getJavaType( pty ), "m" );
              {
                line( "Element e = new Element(" + enm + "," + ns + ");" );
                line( "processReference(e," + ns + "," + enm + "," + onm + ", obj);" );
                line( "processReference(e," + ns + "," + enm + "," + pnm + ", m);" );
                line( "xc.addContent(e);" );
              }
              eforeach();
            }
          }
          eforeach();
        }
        eblock();
      }
    }
    eblock();

  }


  /**
   *  generate method "void fillXMIHeader( Element e, Element eh )"
   *
   * @since    0.0.1
   */
  void generateFillXMIHeader()
  {
    line( "protected void fillXMIHeader( Element eh )" );
    sblock();
    {
      line( "Element d = new Element(\"XMI.documentation\");" );
      line( "Element ex = new Element(\"XMI.exporter\");" );
      line( "ex.setText(getClass().getName());" );
      line( "d.addContent(ex);" );
      line( "eh.addContent(d);" );
    }
    eblock();
  }


  /**
   *  Generate structures that were used in this XMIWriter. This method of
   *  generation exploits the fact that structures do not support inheritance so
   *  only one method could be matched for any given value.
   *
   * @since    0.0.1
   */
  void generateUsedStructs()
  {
    for ( MDataType dt : usedStructs )
    {
      CorbaTcStruct tc = ( CorbaTcStruct ) dt.getTypeCode();
      line( "protected void processStruct( Element e, Namespace ns, String className, String name, " + getJavaType( dt ) + " arg)" );
      sblock();
      {
        line( "Element f = createFieldElement(e,ns, className, name);" );
        for ( CorbaTcField f : tc.getFields() )
        {
          line( "processField( f, arg." + getter( f.getName() ) + ");" );
        }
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
    for ( String pfx : usedNamespaces )
    {
      String ns = getGenerator().getProperty( "impl.xmi.namespace.map." + pfx );
      line( "public static final Namespace " + pfx + "_NAMESPACE = Namespace.getNamespace(\""
           + pfx + "\", \"" + ns + "\" );" );
    }
  }

}


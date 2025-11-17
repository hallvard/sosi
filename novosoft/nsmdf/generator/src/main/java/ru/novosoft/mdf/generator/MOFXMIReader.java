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

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.input.SAXBuilder;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.mof.model.MAggregationKind;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MAttribute;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MClassifier;
import ru.novosoft.mdf.mof.model.MDataType;
import ru.novosoft.mdf.mof.model.MFeature;
import ru.novosoft.mdf.mof.model.MGeneralizableElement;
import ru.novosoft.mdf.mof.model.MImport;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MMultiplicityType;
import ru.novosoft.mdf.mof.model.MNamespace;
import ru.novosoft.mdf.mof.model.MPackage;
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MScopeKind;
import ru.novosoft.mdf.mof.model.MStructuralFeature;
import ru.novosoft.mdf.mof.model.MTag;
import ru.novosoft.mdf.mof.model.MTypedElement;
import ru.novosoft.mdf.mof.model.MVisibilityKind;
import ru.novosoft.mdf.xmi.corba.CorbaTcAlias;
import ru.novosoft.mdf.xmi.corba.CorbaTcAny;
import ru.novosoft.mdf.xmi.corba.CorbaTcBoolean;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnumLabel;
import ru.novosoft.mdf.xmi.corba.CorbaTcField;
import ru.novosoft.mdf.xmi.corba.CorbaTcLong;
import ru.novosoft.mdf.xmi.corba.CorbaTcObjRef;
import ru.novosoft.mdf.xmi.corba.CorbaTcString;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;
import ru.novosoft.mdf.xmi.corba.CorbaTcTypeCode;
import ru.novosoft.mdf.xmi.corba.CorbaTcULong;
import ru.novosoft.mdf.xmi.corba.CorbaTypeCode;
import ru.novosoft.mdf.xmi.corba.XmiAny;

/**
 *  This class read MOF model from file. This implementation is very simplistic
 *  one. It currently ignore elements that are not used in structural
 *  implementaion like operations and exceptions.
 *
 * @author    const
 * @author    mirt
 * @since     0.0.1
 */
public class MOFXMIReader
{
  /**
   *  repository to fill
   *
   * @since    0.0.1
   */
  final MDFRepository repository;
  /**
   *  Map from xmi ids to objects. This map is created on the first pass of the
   *  tree. Later it will be used to link the objects.
   *
   * @since    0.0.1
   */
  final Map<String, MDFElement> id2obj = new HashMap<>();
  /**
   *  MOF namespace that is used for parsing models.
   *
   * @since    0.0.1
   */
  final static Namespace mofNamespace = Namespace.getNamespace( "omg.org/mof.Model/1.3" );


  /**
   *  Constructor for the MOFXMIReader object
   *
   * @param  r  repository where model will be read
   * @param  f  name of file to read
   * @since     0.0.1
   */
  public MOFXMIReader( MDFRepository r, String f )
  {
    try
    {
      repository = r;
      System.out.println( "* Loading file " + f + " ..." );
      InputStream file = new FileInputStream( f );
      Document doc = ( new SAXBuilder() ).build( file );
      Element xmi_content = doc.getRootElement().getChild( "XMI.content" );
      System.out.println( "* DOM tree pass 1 (creating objects with xmi.id) ..." );
      createObjects( xmi_content );
      System.out.println( "* DOM tree pass 2 (creating model) ..." );
      for ( Iterator<Element> i = xmi_content.getChildren().iterator(); i.hasNext();  )
      {
        //r.addRoot();
        processElement( i.next() );
      }
    }
    catch ( RuntimeException ex )
    {
      throw ex;
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  if element contain only one child, this method return it, if it contains
   *  no children it return null, otherwise it throw an exception.
   *
   * @param  e  element to process
   * @return    element that is a child of current element
   * @since
   */
  private Element getOneChild( Element e )
  {
    List<Element> l = e.getChildren();
    if ( l.size() > 1 )
    {
      throw new RuntimeException( "too many children: " + e );
    }
    if ( l.size() == 0 )
    {
      return null;
    }
    return ( Element ) l.get( 0 );
  }


  /**
   *  Gets or create the MDFElement for specified JDOM element. This function is
   *  used on the second pass of JDOM tree.
   *
   * @param  e  element to process
   * @return    created or got MDFElement
   * @since     0.0.1
   */
  private MDFElement getMDFElement( Element e )
  {
    final String xmiId = e.getAttributeValue( "xmi.id" );
    if ( xmiId == null )
    {
      return createMDFElement( e );
    }
    else
    {
      return ( MDFElement ) id2obj.get( xmiId );
    }
  }


  /**
   *  process XMI.any value as child of element
   *
   * @param  e  element child of which contain xmi.any
   * @return    value for xmi.any
   * @since     0.0.1
   */
  private XmiAny processXmiAny( Element e )
  {
    final Element a = getOneChild( e );
    if ( a == null )
    {
      throw new RuntimeException( "XMI.any is expected and not found." + e );
    }
    if ( !"XMI.any".equals( a.getName() ) )
    {
      throw new RuntimeException( "XMI.any is expected and found: " + a );
    }
    final String t = a.getAttributeValue( "xmi.type" );
    if ( "string".equals( t ) )
    {
      return new XmiAny( new CorbaTcString(), a.getText() );
    }
    else
    {
      throw new RuntimeException( "unknown type of XMI.any: " + t );
    }
  }


  /**
   *  process XMI.field value
   *
   * @param  e  XMI.field value
   * @return    value of that field as string
   * @since     0.0.1
   */
  private String processXmiField( Element e )
  {
    if ( !"XMI.field".equals( e.getName() ) )
    {
      throw new RuntimeException( "XMI.field is expected and found: " + e );
    }
    return e.getText();
  }


  /**
   *  Convert string to int value. String is expected to be in decimal format.
   *
   * @param  str  string that need to be converted to int
   * @return      int value
   * @since       0.0.1
   */
  private int toInt( String str )
  {
    try
    {
      return Integer.parseInt( str );
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  convert string to boolean value
   *
   * @param  str  string to be converted
   * @return      boolean value
   * @since       0.0.1
   */
  private boolean toBoolean( String str )
  {
    try
    {
      return Boolean.valueOf( str ).booleanValue();
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  convert string to reference
   *
   * @param  s  id of the object in the file
   * @return    reference to object
   * @since     0.0.1
   */
  private MDFElement toRef( String s )
  {
    return ( MDFElement ) id2obj.get( s );
  }


  /**
   *  convert string to the list of references
   *
   * @param  s  string to convert
   * @return    list of references
   * @since     0.0.1
   */
  private List<MDFElement> toRefList( String s )
  {
    List<MDFElement> rc = new ArrayList<>();
    if ( s == null )
    {
      return rc;
    }
    for ( StringTokenizer stk = new StringTokenizer( s ); stk.hasMoreTokens();  )
    {
      String tk = stk.nextToken();
      MDFElement e = toRef( tk );
      // element could be null because not all elements are processed
      if ( e != null )
      {
        rc.add( e );
      }
    }
    return rc;
  }


  /**
   *  process multiplicity as child of supplied element.
   *
   * @param  e  element that contain multiplicity
   * @return    return the multiplicity object
   * @since     0.0.1
   */
  private MMultiplicityType processMultiplicity( Element e )
  {
    List<Element> l = e.getChildren();
    MMultiplicityType rc = new MMultiplicityType();
    if ( l.size() == 4 )
    {
      // XMI.fields
      rc.setLower( toInt( processXmiField( l.get( 0 ) ) ) );
      rc.setUpper( toInt( processXmiField( l.get( 1 ) ) ) );
      rc.setIsOrdered( toBoolean( processXmiField( l.get( 2 ) ) ) );
      rc.setIsUnique( toBoolean( processXmiField( l.get( 3 ) ) ) );
    }
    else if ( l.size() == 1 )
    {
      // Multiplicity object
      Element m = getOneChild( e );
      rc.setLower( toInt( m.getAttributeValue( "lower" ) ) );
      rc.setUpper( toInt( m.getAttributeValue( "upper" ) ) );
      rc.setIsOrdered( toBoolean( m.getAttributeValue( "is_ordered" ) ) );
      rc.setIsUnique( toBoolean( m.getAttributeValue( "is_unique" ) ) );
    }
    else
    {
      throw new RuntimeException( "unknown format for multiplicity: " + l );
    }
    return rc;
  }


  /**
   *  Process list of owned elements that are childs of specified element
   *
   * @param  e  element that contain owned elements
   * @return    list of owned elements
   * @since     0.0.1
   */
  private List<MDFElement> processOwnedElements( Element e )
  {
    List<MDFElement> rc = new ArrayList<>();
    if ( e == null )
    {
      return rc;
    }
    for ( Iterator<Element> i = e.getChildren().iterator(); i.hasNext();  )
    {
      MDFElement o = processElement( i.next() );
      // not all elements are processed, so there could be nulls
      if ( o != null )
      {
        rc.add( o );
      }
    }
    return rc;
  }


  /**
   *  Process jdom element and create mof model tree.
   *
   * @param  e  JDOM element
   * @return    created and filled MDF element
   * @since     0.0.1
   */
  private MDFElement processElement( Element e )
  {
    MDFElement rc = getMDFElement( e );
    if ( rc == null )
    {
      return rc;
    }
    if ( rc instanceof MModelElement )
    {
      processModelElement( ( MModelElement ) rc, e );
    }
    if ( rc instanceof MTag )
    {
      processTag( ( MTag ) rc, e );
    }
    if ( rc instanceof MDataType )
    {
      processDataType( ( MDataType ) rc, e );
    }
    if ( rc instanceof MAssociation )
    {
      processAssociation( ( MAssociation ) rc, e );
    }
    if ( rc instanceof MAssociationEnd )
    {
      processAssociationEnd( ( MAssociationEnd ) rc, e );
    }
    if ( rc instanceof MAttribute )
    {
      processAttribute( ( MAttribute ) rc, e );
    }
    if ( rc instanceof MClass )
    {
      processClass( ( MClass ) rc, e );
    }
    if ( rc instanceof MClassifier )
    {
      processClassifier( ( MClassifier ) rc, e );
    }
    if ( rc instanceof MFeature )
    {
      processFeature( ( MFeature ) rc, e );
    }
    if ( rc instanceof MGeneralizableElement )
    {
      processGeneralizableElement( ( MGeneralizableElement ) rc, e );
    }
    if ( rc instanceof MImport )
    {
      processImport( ( MImport ) rc, e );
    }
    if ( rc instanceof MNamespace )
    {
      processNamespace( ( MNamespace ) rc, e );
    }
    if ( rc instanceof MPackage )
    {
      processPackage( ( MPackage ) rc, e );
    }
    if ( rc instanceof MReference )
    {
      processReference( ( MReference ) rc, e );
    }
    if ( rc instanceof MStructuralFeature )
    {
      processStructuralFeature( ( MStructuralFeature ) rc, e );
    }
    if ( rc instanceof MTypedElement )
    {
      processTypedElement( ( MTypedElement ) rc, e );
    }
    return rc;
  }


  /**
   *  process ModelElement slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processModelElement( MModelElement rc, Element e )
  {
    rc.setName( e.getAttributeValue( "name" ) );
    rc.setAnnotation( e.getAttributeValue( "annotation" ) );
  }


  /**
   *  process Tag slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processTag( MTag rc, Element e )
  {
    rc.setTagId( e.getAttributeValue( "tagId" ) );
    rc.addValues( processXmiAny( e.getChild( "Tag.values", mofNamespace ) ) );
    rc.setElements( new HashSet<>( toRefList( e.getAttributeValue( "elements" ) ) ) );
  }


  /**
   *  process DataType slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processDataType( MDataType rc, Element e )
  {
    Element t = e.getChild( "DataType.typeCode", mofNamespace );
    rc.setTypeCode( processTypeCode( t ) );
  }


  /**
   *  process Association slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processAssociation( MAssociation rc, Element e )
  {
    rc.setIsDerived( toBoolean( e.getAttributeValue( "isDerived" ) ) );
  }


  /**
   *  process AssociationEnd slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processAssociationEnd( MAssociationEnd rc, Element e )
  {
    rc.setIsNavigable( toBoolean( e.getAttributeValue( "isChangeable" ) ) );
    rc.setAggregation( MAggregationKind.forName( e.getAttributeValue( "aggregation" ) ) );
    rc.setMultiplicity( processMultiplicity( e.getChild( "AssociationEnd.multiplicity", mofNamespace ) ) );
    rc.setIsChangeable( toBoolean( e.getAttributeValue( "isChangeable" ) ) );
  }


  /**
   *  process Attribute slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processAttribute( MAttribute rc, Element e )
  {
    rc.setIsDerived( toBoolean( e.getAttributeValue( "isDerived" ) ) );
  }


  /**
   *  process Class slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processClass( MClass rc, Element e )
  {
    rc.setIsSingleton( toBoolean( e.getAttributeValue( "isSingleton" ) ) );
  }


  /**
   *  process Classifier slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processClassifier( MClassifier rc, Element e )
  {
    // nothing to process
  }


  /**
   *  process Feature slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processFeature( MFeature rc, Element e )
  {
    rc.setScope( MScopeKind.forName( e.getAttributeValue( "scope" ) ) );
    rc.setVisibility( MVisibilityKind.forName( e.getAttributeValue( "visibility" ) ) );
  }


  /**
   *  process GeneralizableElement slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processGeneralizableElement( MGeneralizableElement rc, Element e )
  {
    rc.setIsRoot( toBoolean( e.getAttributeValue( "isRoot" ) ) );
    rc.setIsLeaf( toBoolean( e.getAttributeValue( "isLeaf" ) ) );
    rc.setIsAbstract( toBoolean( e.getAttributeValue( "isAbstract" ) ) );
    rc.setVisibility( MVisibilityKind.forName( e.getAttributeValue( "visibility" ) ) );
    rc.setSupertypes( toRefList( e.getAttributeValue( "supertypes" ) ) );
  }


  /**
   *  process Import slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processImport( MImport rc, Element e )
  {
    rc.setVisibility( MVisibilityKind.forName( e.getAttributeValue( "visibility" ) ) );
    rc.setIsClustered( toBoolean( e.getAttributeValue( "isClustered" ) ) );
    rc.setImportedNamespace( ( MNamespace ) toRef( e.getAttributeValue( "importedNamespace" ) ) );
  }


  /**
   *  process Namespace slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processNamespace( MNamespace rc, Element e )
  {
    rc.setContents( processOwnedElements( e.getChild( "Namespace.contents", mofNamespace ) ) );
  }


  /**
   *  process Package slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processPackage( MPackage rc, Element e )
  {
    // nothing to process
  }


  /**
   *  process Reference slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processReference( MReference rc, Element e )
  {
    rc.setReferencedEnd( ( MAssociationEnd ) toRef( e.getAttributeValue( "referencedEnd" ) ) );
  }


  /**
   *  process StructuralFeature slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processStructuralFeature( MStructuralFeature rc, Element e )
  {
    rc.setMultiplicity( processMultiplicity( e.getChild( "StructuralFeature.multiplicity", mofNamespace ) ) );
    rc.setIsChangeable( toBoolean( e.getAttributeValue( "isChangeable" ) ) );
  }


  /**
   *  process TypedElement slice
   *
   * @param  rc  object to process
   * @param  e   element to use
   * @since      0.0.1
   */
  private void processTypedElement( MTypedElement rc, Element e )
  {
    rc.setType( ( MClassifier ) toRef( e.getAttributeValue( "type" ) ) );
  }


  /**
   *  Create objects that have xmi.id and put them to hash map recursively.
   *
   * @param  e  element to process
   * @since     0.0.1
   */
  private void createObjects( Element e )
  {
    // first walk all childs
    for ( Iterator<Element> ci = e.getChildren().iterator(); ci.hasNext();  )
    {
      createObjects( ci.next() );
    }
    // check if it is not ignored element, if not create it and put to map
    final String xmiId = e.getAttributeValue( "xmi.id" );
    if ( xmiId == null )
    {
      return;
    }
    MDFElement o = createMDFElement( e );
    if ( o != null )
    {
      id2obj.put( xmiId, o );
    }
  }


  /**
   *  create MDFElement by jdom Element
   *
   * @param  e  JDOM element
   * @return    MDFElement
   * @since     0.0.1
   */
  private MDFElement createMDFElement( Element e )
  {
    final String nm = e.getName();
    if ( "Class".equals( nm ) )
    {
      return repository.create( MClass.class );
    }
    if ( "DataType".equals( nm ) )
    {
      return repository.create( MDataType.class );
    }
    if ( "Package".equals( nm ) )
    {
      return repository.create( MPackage.class );
    }
    if ( "Attribute".equals( nm ) )
    {
      return repository.create( MAttribute.class );
    }
    if ( "Tag".equals( nm ) )
    {
      return repository.create( MTag.class );
    }
    if ( "Association".equals( nm ) )
    {
      return repository.create( MAssociation.class );
    }
    if ( "AssociationEnd".equals( nm ) )
    {
      return repository.create( MAssociationEnd.class );
    }
    if ( "Reference".equals( nm ) )
    {
      return repository.create( MReference.class );
    }
    if ( "Import".equals( nm ) )
    {
      return repository.create( MImport.class );
    }
    return null;
  }


  /**
   *  process corba type code
   *
   * @param  e  element that contain corba typecode
   * @return    create corba typecode
   * @since     0.0.1
   */
  private static CorbaTypeCode processTypeCode( Element e )
  {
    Element corba_type_code = e.getChild( "XMI.CorbaTypeCode" );
    Element ret_type = ( Element ) corba_type_code.getChildren().get( 0 );
    String type_name = ret_type.getName();
    if ( type_name.equals( "XMI.CorbaTcEnum" ) )
    {
      String tcName = ret_type.getAttributeValue( "xmi.tcName" );
      String tcId = ret_type.getAttributeValue( "xmi.tcId" );
      Iterator<Element> enums = ret_type.getChildren().iterator();
      List<CorbaTcEnumLabel> lits = new ArrayList<>();
      while ( enums.hasNext() )
      {
        Element enumLabel = enums.next();
        if ( enumLabel.getName().equals( "XMI.CorbaTcEnumLabel" ) )
        {
          lits.add( new CorbaTcEnumLabel( enumLabel.getAttributeValue( "xmi.tcName" ) ) );
        }
      }
      return new CorbaTcEnum( tcName, tcId, lits );
    }
    else if ( type_name.equals( "XMI.CorbaTcLong" ) )
    {
      return new CorbaTcLong();
    }
    else if ( type_name.equals( "XMI.CorbaTcAlias" ) )
    {
      String tcName = ret_type.getAttributeValue( "xmi.tcName" );
      String tcId = ret_type.getAttributeValue( "xmi.tcId" );
      return new CorbaTcAlias( tcName, tcId, processTypeCode( ret_type ) );
    }
    else if ( type_name.equals( "XMI.CorbaTcString" ) )
    {
      return new CorbaTcString( ( Integer.valueOf( ret_type.getAttributeValue( "xmi.tcLength" ) ) ).intValue() );
    }
    else if ( type_name.equals( "XMI.CorbaTcBoolean" ) )
    {
      return new CorbaTcBoolean();
    }
    else if ( type_name.equals( "XMI.CorbaTcStruct" ) )
    {
      String tcName = ret_type.getAttributeValue( "xmi.tcName" );
      String tcId = ret_type.getAttributeValue( "xmi.tcId" );
      List<CorbaTcField> fs = new ArrayList<>();
      Iterator<Element> childs = ret_type.getChildren().iterator();
      while ( childs.hasNext() )
      {
        Element ch = ( Element ) childs.next();
        if ( ch.getName().equals( "XMI.CorbaTcField" ) )
        {
          fs.add( new CorbaTcField( ch.getAttributeValue( "xmi.tcName" ), processTypeCode( ch ) ) );
        }
      }
      return new CorbaTcStruct( tcName, tcId, fs );
    }
    else if ( type_name.equals( "XMI.CorbaTcObjRef" ) )
    {
      String tcName = ret_type.getAttributeValue( "xmi.tcName" );
      String tcId = ret_type.getAttributeValue( "xmi.tcId" );
      return new CorbaTcObjRef( tcName, tcId );
    }
    else if ( type_name.equals( "XMI.CorbaTcUlong" ) )
    {
      return new CorbaTcULong();
    }
    else if ( type_name.equals( "XMI.CorbaTcTypeCode" ) )
    {
      return new CorbaTcTypeCode();
    }
    else if ( type_name.equals( "XMI.CorbaTcAny" ) )
    {
      return new CorbaTcAny();
    }
    throw new RuntimeException( "unknow typecode kind: " + type_name );
  }
}


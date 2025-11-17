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

package ru.novosoft.mdf.impl;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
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
import ru.novosoft.mdf.xmi.XMIReader;
import ru.novosoft.mdf.xmi.corba.CorbaTcAlias;
import ru.novosoft.mdf.xmi.corba.CorbaTcAny;
import ru.novosoft.mdf.xmi.corba.CorbaTcBoolean;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnumLabel;
import ru.novosoft.mdf.xmi.corba.CorbaTcField;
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
 *  Base class for XMI 1.1 JDOM reader. Slow version. It just construct JDOM
 *  tree and then process it. It also do not perform element checking and assume
 *  correct model. It should work for correct models and die on incorrect ones.
 *  This class needs to be rewritten for SAX2 later.
 *
 * @author    const
 * @author    mirt
 * @since     0.0.1
 */
public abstract class XMI11ReaderJDOM extends XMIReader
{
  /**
   *  repository to fill
   *
   * @since    0.0.1
   */
  protected MDFRepository repository;
  /**
   *  Map from xmi ids to objects. This map is created on the first pass of the
   *  tree. Later it will be used to link the objects.
   *
   * @since    0.0.1
   */
  final Map<String, Object> id2obj = new HashMap<>();


  /**
   *  Constructor for the XMI11ReaderJDOM object
   *
   * @since    0.0.1
   */
  protected XMI11ReaderJDOM()
  {
    // do nothing
  }


  /**
   *  read contents of file to mdf repository
   *
   * @param  r     repository
   * @param  file  file to read
   * @since        0.0.1
   */
  public void read( MDFRepository r, String file )
  {
    try
    {
      read( r, new FileInputStream( file ) );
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
   *  read input stream to mdf repository
   *
   * @param  r   repository
   * @param  is  stream to read
   * @since      0.0.1
   */
  public void read( MDFRepository r, InputStream is )
  {
    try
    {
      read( r, ( new SAXBuilder() ).build( is ) );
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
   *  read JDOM document to mdf repository
   *
   * @param  r    repository
   * @param  doc  Description of Parameter
   * @since       0.0.1
   */
  public void read( MDFRepository r, Document doc )
  {
    try
    {
      repository = r;
      Element xmi_content = doc.getRootElement().getChild( "XMI.content" );
      // pass 1: create objects with xmi.id
      createObjects( xmi_content );
      // pass 1: create structure
      for ( Iterator<Element> i = xmi_content.getChildren().iterator(); i.hasNext();  )
      {
        //r.addRoot();
        Element xe = i.next();
        MDFElement me = processElement( xe );
        if ( me == null )
        {
          processAssociation( xe );
        }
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
   *  get field list
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            found elements
   * @since             0.0.1
   */
  protected final List<Element> getFieldElements( Element e, Namespace ns, String className, String name )
  {
    return e.getChildren( className + "." + name, ns );
  }


  /**
   *  get field
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            found element
   * @since             0.0.1
   */
  protected final Element getFieldElement( Element e, Namespace ns, String className, String name )
  {
    return e.getChild( className + "." + name, ns );
  }


  /**
   *  Process string
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            string value
   * @since             0.0.1
   */
  protected final String processString( Element e, Namespace ns, String className, String name )
  {
    return e.getAttributeValue( name );
  }


  /**
   *  Process enum
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            enum literal as string
   * @since             0.0.1
   */
  protected final String processEnum( Element e, Namespace ns, String className, String name )
  {
    return e.getAttributeValue( name );
  }


  /**
   *  Process string collection
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @param  c          collection where elements will be added
   * @return            string value
   * @since             0.0.1
   */
  protected final Collection<String> processStringCollection( Element e, Namespace ns, String className, String name, Collection<String> c )
  {
    for ( Iterator<Element> i = getFieldElements( e, ns, className, name ).iterator();
        i.hasNext();  )
    {
      Element f = i.next();
      c.add( f.getText() );
    }
    return c;
  }


  /**
   *  Process jdom element and create mof model tree.
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @param  c          collection to fill
   * @return            filled collection
   * @since             0.0.1
   */
  protected Collection<MDFElement> processOwnedElements( Element e, Namespace ns, String className, String name, Collection<MDFElement> c )
  {
    Element f = getFieldElement( e, ns, className, name );
    if ( f != null )
    {
      for ( Iterator<Element> i = f.getChildren().iterator();
          i.hasNext();  )
      {
        Element o = i.next();
        MDFElement me = processElement( o );
        if ( me != null )
        {
          c.add( me );
        }
        else
        {
          throw new RuntimeException( "element is not recognized " + o );
        }
      }
    }
    return c;
  }


  /**
   *  Process jdom element and create mof model tree.
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            created element
   * @since             0.0.1
   */
  protected MDFElement processOwnedElement( Element e, Namespace ns, String className, String name )
  {
    Element f = getFieldElement( e, ns, className, name );
    if ( f != null )
    {
      Element o = getOneChild( f );
      if ( o != null )
      {
        return processElement( o );
      }
    }
    return null;
  }


  /**
   *  Process any collection
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @param  c          Description of Parameter
   * @return            string value
   * @since             0.0.1
   */
  protected final Collection<XmiAny> processAnyCollection( Element e, Namespace ns, String className, String name, Collection<XmiAny> c )
  {
    for ( Iterator<Element> i = getFieldElements( e, ns, className, name ).iterator();
        i.hasNext();  )
    {
      Element f = i.next();
      c.add( processXmiAny( f ) );
    }
    return c;
  }


  /**
   *  Process int
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            int value
   * @since             0.0.1
   */
  protected final int processInt( Element e, Namespace ns, String className, String name )
  {
    return toInt( e.getAttributeValue( name ) );
  }


  /**
   *  Process boolean
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            boolean value
   * @since             0.0.1
   */
  protected final boolean processBoolean( Element e, Namespace ns, String className, String name )
  {
    return toBoolean( e.getAttributeValue( name ) );
  }


  /**
   *  Process ref
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            reference
   * @since             0.0.1
   */
  protected final MDFElement processReference( Element e, Namespace ns, String className, String name )
  {
    return toRef( e.getAttributeValue( name ) );
  }


  /**
   *  Process ref list
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @param  c          Description of Parameter
   * @return            reference
   * @since             0.0.1
   */
  protected final Collection<MDFElement> processReferenceList( Element e, Namespace ns, String className, String name, Collection<MDFElement> c )
  {
    return toRefList( e.getAttributeValue( name ), c );
  }


  /**
   *  Process corba typecode
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            typecode
   * @since             0.0.1
   */
  protected final CorbaTypeCode processTypeCode( Element e, Namespace ns, String className, String name )
  {
    Element f = getFieldElement( e, ns, className, name );
    return getTypeCode( f );
  }


  /**
   *  Process XMI.any
   *
   * @param  e          base element
   * @param  ns         namespace
   * @param  className  class name
   * @param  name       name of feature
   * @return            typecode
   * @since             0.0.1
   */
  protected final XmiAny processAny( Element e, Namespace ns, String className, String name )
  {
    Element f = getFieldElement( e, ns, className, name );
    return processXmiAny( f );
  }


  /**
   *  process XMI.field value
   *
   * @param  e  XMI.field value
   * @return    value of that field as string
   * @since     0.0.1
   */
  protected String processXmiField( Element e )
  {
    if ( !"XMI.field".equals( e.getName() ) )
    {
      throw new RuntimeException( "XMI.field is expected and found: " + e );
    }
    return e.getText();
  }


  /**
   *  process XMI.field value
   *
   * @param  e  XMI.field value
   * @return    value of that field as int
   * @since     0.0.1
   */
  protected int processXmiFieldInt( Element e )
  {
    return toInt( processXmiField( e ) );
  }


  /**
   *  process XMI.field value
   *
   * @param  e  XMI.field value
   * @return    value of that field as boolean
   * @since     0.0.1
   */
  protected boolean processXmiFieldBoolean( Element e )
  {
    return toBoolean( processXmiField( e ) );
  }


  /**
   *  create MDFElement by jdom Element
   *
   * @param  e  JDOM element
   * @return    MDFElement
   * @since     0.0.1
   */
  protected abstract MDFElement createMDFElement( Element e );


  /**
   *  Process properties defined for a MDFElement. This method is implmented by
   *  generator
   *
   * @param  me  MDFElement
   * @param  xe  JDOM element
   * @since      0.0.1
   */
  protected abstract void processElementContent( MDFElement me, Element xe );


  /**
   *  convert string to boolean value
   *
   * @param  str  string to be converted
   * @return      boolean value
   * @since       0.0.1
   */
  protected boolean toBoolean( String str )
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
  protected MDFElement toRef( String s )
  {
    return ( MDFElement ) id2obj.get( s );
  }


  /**
   *  convert string to the list of references
   *
   * @param  s   string to convert
   * @param  rc  Description of Parameter
   * @return     list of references
   * @since      0.0.1
   */
  protected Collection<MDFElement> toRefList( String s, Collection<MDFElement> rc )
  {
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
   *  process association element
   *
   * @param  e  element to process
   * @since 0.0.2
   */
  protected abstract void processAssociation( Element e );


  /**
   *  if element contain only one child, this method return it, if it contains
   *  no children it return null, otherwise it throw an exception.
   *
   * @param  e  element to process
   * @return    element that is a child of current element
   * @since     0.0.1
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
    return l.get( 0 );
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
      throw new RuntimeException( "XMI.any is expected and nothing found" );
    }
    if ( !"XMI.any".equals( a.getName() ) )
    {
      throw new RuntimeException( "XMI.any is expected and found: " + a );
    }
    final String t = a.getAttributeValue( "xmi.type" );
    final String nm = a.getAttributeValue( "xmi.name" );
    if ( "string".equals( t ) )
    {
      return new XmiAny( new CorbaTcString(), a.getText(), nm );
    }
    else if ( "uLong".equals( t ) )
    {
      try
      {
        return new XmiAny( new CorbaTcULong(), Integer.valueOf( a.getText() ), nm );
      }
      catch ( Exception ex )
      {
        throw new RuntimeException( "interger parsing error, text: " + a.getText() + " ex: " + ex.toString() );
      }
    }
    else
    {
      throw new RuntimeException( "unknown type of XMI.any: " + t );
    }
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
    if ( rc != null )
    {
      processElementContent( rc, e );
    }
    return rc;
  }



  /**
   *  get corba type code
   *
   * @param  e  element that contain corba typecode
   * @return    created corba typecode
   * @since     0.0.1
   */
  private static CorbaTypeCode getTypeCode( Element e )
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
        Element enumLabel = ( Element ) enums.next();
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
      return new CorbaTcAlias( tcName, tcId, getTypeCode( ret_type ) );
    }
    else if ( type_name.equals( "XMI.CorbaTcString" ) )
    {
      return new CorbaTcString( ( Integer.valueOf( ret_type.getAttributeValue( "xmi.tcLength" ) ) ).intValue() );
    }
    else if ( type_name.equals( "XMI.CorbaTcBoolean" ) )
    {
      return new CorbaTcBoolean();
    }
    else if ( type_name.equals( "XMI.CorbaTcFloat" ) )
    {
      return new CorbaTcFloat();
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
          fs.add( new CorbaTcField( ch.getAttributeValue( "xmi.tcName" ), getTypeCode( ch ) ) );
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


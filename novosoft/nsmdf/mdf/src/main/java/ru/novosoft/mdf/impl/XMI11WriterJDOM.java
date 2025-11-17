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

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.xmi.XMIWriter;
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
 *  Base class for XMI 1.1 JDOM writer. Slow version. It just construct JDOM
 *  tree and then saves it to the stream. It also do not perform element
 *  checking and assume correct model. It should work for correct models and die
 *  on incorrect ones. This class needs to be rewritten for SAX2 later.
 *
 * @author    const
 * @since     0.0.1
 */
public abstract class XMI11WriterJDOM extends XMIWriter
{
  /**
   *  Map from element 2 id
   *
   * @since    0.0.1
   */
  Map<MDFElement, String> element2xmiid = new HashMap<>();
  /**
   *  counter for xmiId generation
   *
   * @since    0.0.1
   */
  long xmiIdCount = 0;

  /**
   *  repository
   *
   * @since 0.0.2
   */
  protected MDFRepository repository;


  /**
   *  Constructor for the XMI11WriterJDOM object
   *
   * @since    0.0.1
   */
  public XMI11WriterJDOM()
  {
    // it just do nothing
  }


  /**
   *  Write MDF repository to file
   *
   * @param  r     repository
   * @param  file  file to write to
   * @since        0.0.1
   */
  public void write( MDFRepository r, String file )
  {
    try
    {
      write( r, new FileOutputStream( file ) );
    }
    catch ( IOException ex )
    {
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  Write MDF repository to output stream.
   *
   * @param  r    repository
   * @param  out  Description of Parameter
   * @since       0.0.1
   */
  public void write( MDFRepository r, OutputStream out )
  {
    // save document
    try
    {
      new XMLOutputter(Format.getPrettyFormat()).output( createDocument( r ), out );
    }
    catch ( IOException ex )
    {
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  Write content of file to MDF repository
   *
   * @param  r  repository
   * @return    Description of the Returned Value
   * @since     0.0.1
   */
  public Document createDocument( MDFRepository r )
  {
    repository = r;
    Element e = new Element( "XMI" );
    Document doc = new Document( e );
    e.setAttribute( "xmi.version", "1.1" );
    Element eh = new Element( "XMI.header" );
    fillXMIHeader( eh );
    e.addContent( eh );
    Element ec = new Element( "XMI.content" );
    processOwnedElements( ec, r.getRoots() );
    processAssociations( ec );
    e.addContent( ec );
    return doc;
  }


  /**
   *  get xmi id for element
   *
   * @param  e  mdf element
   * @return    The xmi.id value
   * @since     0.0.1
   */
  protected final String getXMIId( MDFElement e )
  {
    String rc = ( String ) element2xmiid.get( e );
    if ( rc == null )
    {
      rc = "a" + xmiIdCount;
      xmiIdCount++;
      element2xmiid.put( e, rc );
    }
    return rc;
  }


  /**
   *  get xmi name for enumration literal. This method is implmented by
   *  generator
   *
   * @param  val  some enumeration literal
   * @return      The ValueForEnum value
   * @since       0.0.1
   */
  protected abstract String getValueForEnum( Object val );


  /**
   *  This method processes associations
   *
   * @param  ec  XMI.contents element
   * @since      0.0.2
   */
  protected abstract void processAssociations( Element ec );


  /**
   *  Fill additional fields in XMI header
   *
   * @param  e  XMI.header element
   * @since     0.0.1
   */
  protected abstract void fillXMIHeader( Element e );


  /**
   *  process owned elements
   *
   * @param  e   parent elemtn
   * @param  ch  list of owned elements
   * @since      0.0.1
   */
  protected final void processOwnedElements( Element e, Collection<MDFElement> ch )
  {
    for ( Iterator<MDFElement> i = ch.iterator(); i.hasNext();  )
    {
      MDFElement m = i.next();
      Element c = processElement( m );
      e.addContent( c );
    }
  }



  /**
   *  Process element for MDFElement
   *
   * @param  e  MDFElement
   * @return    JDOM element
   * @since     0.0.1
   */
  protected Element processElement( MDFElement e )
  {
    Element rc = createElement( e );
    rc.setAttribute( "xmi.id", getXMIId( e ) );
    processElementContent( e, rc );
    return rc;
  }



  /**
   *  Process enum value
   *
   * @param  e          JDOM element to modify
   * @param  name       Description of Parameter
   * @param  val        enum value
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processEnum( Element e, Namespace n, String className, String name, Object val )
  {
    if ( val != null )
    {
      e.setAttribute( name, getValueForEnum( val ) );
    }
  }


  /**
   *  Process boolean value
   *
   * @param  e          JDOM element to modify
   * @param  name       Description of Parameter
   * @param  val        boolean value
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processBoolean( Element e, Namespace n, String className, String name, boolean val )
  {
    e.setAttribute( name, "" + val );
  }


  /**
   *  Process int value
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  val        int value
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processInt( Element e, Namespace n, String className, String name, int val )
  {
    e.setAttribute( name, "" + val );
  }


  /**
   *  process TypeCode
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  val        TypeCode
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processTypeCode( Element e, Namespace n, String className, String name, CorbaTypeCode val )
  {
    if ( val != null )
    {
      Element f = createFieldElement( e, n, className, name );
      f.addContent( processTypeCode( val ) );
    }
  }


  /**
   *  Process string
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  val        String value
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processString( Element e, Namespace n, String className, String name, String val )
  {
    if ( val != null )
    {
      e.setAttribute( name, val );
    }
  }


  /**
   *  create element for field and add it to parent element
   *
   * @param  p          parent element
   * @param  name       field name
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @return            created element
   * @since             0.0.1
   */
  protected final Element createFieldElement( Element p, Namespace n, String className, String name )
  {
    Element rc = new Element( className + "." + name, n );
    p.addContent( rc );
    return rc;
  }


  /**
   *  Process XMI.any
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  val        String value
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processAny( Element e, Namespace n, String className, String name, XmiAny val )
  {
    if ( val != null )
    {
      Element f = createFieldElement( e, n, className, name );
      Element x = new Element( "XMI.any" );
      f.addContent( x );
      if ( val.getName() != null )
      {
        x.setAttribute( "xmi.name", val.getName() );
      }
      if ( val.getTypeCode() instanceof CorbaTcString )
      {
        x.setAttribute( "xmi.type", "string" );
        x.setText( ( String ) val.getValue() );
      }
      else if ( val.getTypeCode() instanceof CorbaTcULong )
      {
        x.setAttribute( "xmi.type", "uLong" );
        x.setText( val.getValue().toString() );
      }
      else
      {
        throw new RuntimeException( "do not know how to handle object in XMI.any " + val );
      }
    }
  }


  /**
   *  Process XMI.any collections
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  vals       collection of xmi.any values
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processAnyCollection( Element e, Namespace n, String className, String name, Collection<XmiAny> vals )
  {
    for ( Iterator<XmiAny> i = vals.iterator(); i.hasNext();  )
    {
      processAny( e, n, className, name, i.next() );
    }
  }


  /**
   *  Process String collections
   *
   * @param  e          JDOM element to modify
   * @param  name       name of element
   * @param  vals       collection of String values
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processStringCollection( Element e, Namespace n, String className, String name, Collection<String> vals )
  {
    for ( Iterator<String> i = vals.iterator(); i.hasNext();  )
    {
      Element f = createFieldElement( e, n, className, name );
      f.setText( i.next() );
    }
  }


  /**
   *  process owned elements
   *
   * @param  e          parent elemtn
   * @param  ch         collection of owned elements
   * @param  name       field name
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processOwnedElements( Element e, Namespace n, String className, String name, Collection<MDFElement> ch )
  {
    if ( ch.size() > 0 )
    {
      Element f = createFieldElement( e, n, className, name );
      processOwnedElements( f, ch );
    }
  }


  /**
   *  process owned element
   *
   * @param  e          parent elemtn
   * @param  ch         owned element
   * @param  name       field name
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processOwnedElement( Element e, Namespace n, String className, String name, MDFElement ch )
  {
    if ( ch != null )
    {
      Element f = createFieldElement( e, n, className, name );
      f.addContent( processElement( ch ) );
    }
  }


  /**
   *  Process reference to other element
   *
   * @param  e          JDOM element to modify
   * @param  name       Description of Parameter
   * @param  ref        referenced MDFElement
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processReference( Element e, Namespace n, String className, String name, MDFElement ref )
  {
    if ( ref != null )
    {
      e.setAttribute( name, getXMIId( ref ) );
    }
  }


  /**
   *  Process references to other element
   *
   * @param  e          JDOM element to modify
   * @param  name       Description of Parameter
   * @param  refs       referenced MDFElement
   * @param  n          Description of Parameter
   * @param  className  Description of Parameter
   * @since             0.0.1
   */
  protected final void processReferenceList( Element e, Namespace n, String className, String name, Collection<MDFElement> refs )
  {
    StringBuffer a = new StringBuffer();
    boolean first = true;
    for ( Iterator<MDFElement> i = refs.iterator(); i.hasNext();  )
    {
      if ( first )
      {
        first = false;
      }
      else
      {
        a.append( ' ' );
      }
      a.append( getXMIId( i.next() ) );
    }
    if ( a.length() != 0 )
    {
      e.setAttribute( name, a.toString() );
    }
  }


  /**
   *  Process create XMI element by MDFElement. This method is implmented by
   *  generator
   *
   * @param  e  Description of Parameter
   * @return    JDOM element
   * @since     0.0.1
   */
  protected abstract Element createElement( MDFElement e );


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
   *  convert typecode to element
   *
   * @param  val  a typecode
   * @return      element representing typecode
   * @since       0.0.1
   */
  protected final Element processTypeCode( CorbaTypeCode val )
  {
    Element rc = new Element( "XMI.CorbaTypeCode" );
    Element v;
    if ( val instanceof CorbaTcAlias )
    {
      v = new Element( "XMI.CorbaTcAlias" );
      v.setAttribute( "xmi.tcName", val.getName() );
      v.setAttribute( "xmi.tcId", val.getId() );
      v.addContent( processTypeCode( val.getType() ) );
    }
    else if ( val instanceof CorbaTcAny )
    {
      v = new Element( "XMI.CorbaTcAny" );
    }
    else if ( val instanceof CorbaTcBoolean )
    {
      v = new Element( "XMI.CorbaTcBoolean" );
    }
    else if ( val instanceof CorbaTcFloat )
    {
      v = new Element( "XMI.CorbaTcFloat" );
    }
    else if ( val instanceof CorbaTcEnum )
    {
      v = new Element( "XMI.CorbaTcEnum" );
      v.setAttribute( "xmi.tcName", val.getName() );
      v.setAttribute( "xmi.tcId", val.getId() );
      for ( Iterator<CorbaTcEnumLabel> i = ( ( CorbaTcEnum ) val ).getLabels().iterator(); i.hasNext();  )
      {
        CorbaTcEnumLabel l = ( CorbaTcEnumLabel ) i.next();
        Element le = new Element( "XMI.CorbaTcEnumLabel" );
        le.setAttribute( "xmi.tcName", l.getName() );
        v.addContent( le );
      }
    }
    else if ( val instanceof CorbaTcLong )
    {
      v = new Element( "XMI.CorbaTcLong" );
    }
    else if ( val instanceof CorbaTcObjRef )
    {
      v = new Element( "XMI.CorbaTcObjRef" );
      v.setAttribute( "xmi.tcName", val.getName() );
      v.setAttribute( "xmi.tcId", val.getId() );
    }
    else if ( val instanceof CorbaTcString )
    {
      v = new Element( "XMI.CorbaTcString" );
      v.setAttribute( "xmi.tcLength", "" + ( ( CorbaTcString ) val ).getLength() );
    }
    else if ( val instanceof CorbaTcStruct )
    {
      v = new Element( "XMI.CorbaTcStruct" );
      v.setAttribute( "xmi.tcName", val.getName() );
      v.setAttribute( "xmi.tcId", val.getId() );
      for ( Iterator<CorbaTcField> i = ( ( CorbaTcStruct ) val ).getFields().iterator(); i.hasNext();  )
      {
        CorbaTcField l = ( CorbaTcField ) i.next();
        Element le = new Element( "XMI.CorbaTcField" );
        le.setAttribute( "xmi.tcName", l.getName() );
        le.addContent( processTypeCode( l.getType() ) );
        v.addContent( le );
      }
    }
    else if ( val instanceof CorbaTcULong )
    {
      v = new Element( "XMI.CorbaTcULong" );
    }
    else if ( val instanceof CorbaTcTypeCode )
    {
      v = new Element( "XMI.CorbaTcTypeCode" );
    }
    else
    {
      throw new RuntimeException( "Unknown typecode: " + val );
    }
    rc.addContent( v );
    return rc;
  }


  /**
   *  Process integer field
   *
   * @param  e    parent element
   * @param  arg  argument to process
   * @since       0.0.1
   */
  protected final void processField( Element e, int arg )
  {
    Element f = new Element( "XMI.field" );
    f.setText( "" + arg );
    e.addContent( f );
  }


  /**
   *  Process boolean field
   *
   * @param  e    parent element
   * @param  arg  argument to process
   * @since       0.0.1
   */
  protected final void processField( Element e, boolean arg )
  {
    Element f = new Element( "XMI.field" );
    f.setText( "" + arg );
    e.addContent( f );
  }
}


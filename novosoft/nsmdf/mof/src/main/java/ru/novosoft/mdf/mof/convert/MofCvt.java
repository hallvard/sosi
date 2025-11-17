package ru.novosoft.mdf.mof.convert;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.Namespace;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;
import java.util.*;
/**
 *  Convertor from old mof format to new mof format. this class is tuned to
 *  convert MOF 1.3 model itself. It is not intended to handle other models. But
 *  it could be updated to handle other models like UML 1.3 models later if
 *  needed.
 *
 * @author    const
 * @since     0.0.1
 */
public class MofCvt
{
  /**
   *  if true, structs will be converted to classes
   *
   * @since    0.0.1
   */
  private boolean convertStructsToClass = true;
  /**
   *  Mof namespace
   *
   * @since    0.0.1
   */
  private Namespace ns = Namespace.getNamespace( "Model", "omg.org/mof.Model/1.3" );
  /**
   *  current id. used in id allocation procedure
   *
   * @since    0.0.1
   */
  private int currentId = 0;
  /**
   *  set of attributes in source file
   *
   * @since    0.0.1
   */
  private Set<String> attributes = new HashSet<>();
  /**
   *  set of elements in the source file
   *
   * @since    0.0.1
   */
  private Set<String> elements = new HashSet<>();


  /**
   *  Constructor for the MofCvt object.
   *
   * @since    0.0.1
   */
  MofCvt()
  {
    attributes.add( "Model.ModelElement.annotation" );
    elements.add( "Model.Namespace.contents" );
  }


  /**
   *  Run method for the class.
   *
   * @exception  Exception  Description of Exception
   * @since                 0.0.1
   */
  public void run() throws Exception
  {
    // load document
    Document srcDoc = new SAXBuilder().build( System.in );
    Element sr = srcDoc.getRootElement();
    Element t = sr.getChild( "XMI.header" );
    t = ( Element ) t.clone();
    Element dr = new Element( "XMI" );
    Document dstDoc = new Document( dr );
    // convert head and other sections
    dr.setAttribute( "xmi.version", "1.1" );
    dr.addContent( t );
    t = new Element( "XMI.content" );
    dr.addContent( t );
    // build new document
    for ( Iterator<Element> i = sr.getChild( "XMI.content" ).getChildren().iterator(); i.hasNext();  )
    {
      t.addContent( convert( i.next() ) );
    }
    // save document
    new XMLOutputter(Format.getPrettyFormat()).output( dstDoc, System.out );
  }


  /**
   *  convert mof element.
   *
   * @param  e              input element
   * @return                result of conversion
   * @exception  Exception  Description of Exception
   * @since                 0.0.1
   */
  public Element convert( Element e ) throws Exception
  {
    Element rc = createElement( e );
    String id = e.getAttributeValue( "xmi.id" );
    if ( id != null )
    {
      rc.setAttribute( "xmi.id", id );
    }

    System.err.println( "processing: " + id + " - " + e );
    List<Element> cl = e.getChildren();
    if ( cl.size() == 0 )
    {
      throw new RuntimeException( "something wrong, no children: " + e );
    }
    for ( Iterator<Element> i = cl.iterator(); i.hasNext();  )
    {
      Element c = i.next();
      String nm = c.getName();
      nm = nm.substring( nm.lastIndexOf( "." ) + 1 );
      if ( "multiplicity".equals( nm ) )
      {
        Element cc = createElement( c );
        cc.addContent( convertMultiplicity( c ) );
        rc.addContent( cc );
        continue;
      }
      List<Element> l = c.getChildren();
      if ( l.size() == 0 )
      {
        // should be attribute thing or empty element
        String v = c.getAttributeValue( "xmi.value" );
        if ( v != null )
        {
          rc.setAttribute( nm, v );
          continue;
        }
        if ( c.getTextTrim().length() != 0 )
        {
          rc.setAttribute( nm, c.getText() );
          continue;
        }
        else
        {
          if ( attributes.contains( c.getName() ) )
          {
            rc.setAttribute( nm, "" );
            continue;
          }
          if ( elements.contains( c.getName() ) )
          {
            rc.addContent( createElement( c ) );
            continue;
          }
          throw new RuntimeException( "unrecognized element kind (empty content): " + c );
        }
      }
      else
      {
        Element sc = ( Element ) l.get( 0 );
        if ( sc.getName().startsWith( "XMI." ) )
        {
          // XMI.something and not mulitplicity - just copy content
          Element cc = createElement( c );
          for ( Iterator<Element> j = l.iterator(); j.hasNext();  )
          {
            cc.addContent( j.next().clone() );
          }
          rc.addContent( cc );
          continue;
        }
        if ( sc.getAttributeValue( "xmi.idref" ) != null )
        {
          StringBuffer b = new StringBuffer();
          boolean f = true;
          for ( Iterator<Element> j = l.iterator(); j.hasNext();  )
          {
            if ( f )
            {
              f = false;
            }
            else
            {
              b.append( ' ' );
            }
            b.append( ( ( Element ) j.next() ).getAttributeValue( "xmi.idref" ) );
          }
          rc.setAttribute( nm, b.toString() );
          continue;
        }
        else
        {
          Element cc = createElement( c );
          for ( Iterator<Element> j = l.iterator(); j.hasNext();  )
          {
            cc.addContent( convert( j.next() ) );
          }
          rc.addContent( cc );
          continue;
        }
        //throw new RuntimeException( "do not know what is it: " + c );
      }
    }
    return rc;
  }


  /**
   *  Generate id
   *
   * @return    The Id value
   * @since     0.0.1
   */
  String getId()
  {
    return "g" + currentId++;
  }


  /**
   *  Description of the Method
   *
   * @param  c  Description of Parameter
   * @return    Description of the Returned Value
   * @since
   */
  Element convertMultiplicity( Element c )
  {
    Element rc = new Element( "MultiplicityType", ns );
    // get element
    List<Element> l = c.getChildren();
    Element lo = l.get( 0 );
    Element up = l.get( 1 );
    Element or = l.get( 2 );
    Element un = l.get( 3 );
    // set attributes
    rc.setAttribute( "lower", lo.getTextTrim() );
    rc.setAttribute( "upper", up.getTextTrim() );
    rc.setAttribute( "is_ordered", or.getTextTrim() );
    rc.setAttribute( "is_unique", un.getTextTrim() );
    return rc;
  }


  /**
   *  create element by source element
   *
   * @param  e  source element
   * @return    returned element
   * @since     0.0.1
   */
  Element createElement( Element e )
  {
    if ( !e.getName().startsWith( "Model." ) )
    {
      throw new RuntimeException( "something wrong, not mof class: " + e );
    }
    return new Element( e.getName().substring( 6 ), ns );
  }



  /**
   *  program entry point
   *
   * @param  args           arguments to the main method
   * @exception  Exception  Description of Exception
   * @since                 0.0.1
   */
  public static void main( String args[] ) throws Exception
  {
    ( new MofCvt() ).run();
  }
}


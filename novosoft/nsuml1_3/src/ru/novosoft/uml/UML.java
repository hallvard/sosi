/*
 * Novosoft UML 1.3 library for Java.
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
package ru.novosoft.uml;
import java.util.*;
import ru.novosoft.mdf.*;
import ru.novosoft.uml.foundation.extension_mechanisms.*;
import ru.novosoft.uml.foundation.core.*;
import ru.novosoft.uml.foundation.data_types.*;
import ru.novosoft.uml.model_management.*;

/**
 *  UML 1.3 utility class. This class contains common methods that are often
 *  needed for different kinds of applications that use UML.
 *
 * @author    const
 * @author    kamensky
 * @since     0.0.2
 */
public final class UML
{
  /**
   *  This constant is upper bound for unbounded multiplicity
   *
   * @since 0.0.2
   */
  public final static int UNBOUNDED = -1;


  /**
   *  Sets tagged value to model element
   *
   * @param  me     model element
   * @param  key    key for tagged value
   * @param  value  new value
   * @since         0.0.2
   */
  public static void setTaggedValue( MModelElement me, String key, String value )
  {
    MTaggedValue tv = lookUpTaggedValue( me, key );
    if ( tv == null )
    {
      tv = ( MTaggedValue ) me.mdfGetRepository().create( MTaggedValue.class );
      tv.setTag( key );
      tv.setValue( value );
      tv.setModelElement( me );
    }
    else
    {
      tv.setValue( value );
    }
  }


  /**
   *  Sets stereotype for model element
   *
   * @param  me  model element
   * @param  s   stereotype
   * @since      0.0.2
   */
  public static void setStereotype( MModelElement me, MStereotype s )
  {
    MDFRepository r = me.mdfGetRepository();
    MAStereotypeExtendedElement a = ( MAStereotypeExtendedElement ) r.getMetaObject( MAStereotypeExtendedElement.class );
    a.setStereotype( me, s );
  }


  /**
   *  get children for GeneralizableElement
   *
   * @param  ge  GeneralizableElement
   * @return     children
   * @since      0.0.2
   */
  public static Set getChildren( MGeneralizableElement ge )
  {
    HashSet rc = new HashSet();
    Iterator i = ge.getSpecialization().iterator();
    while ( i.hasNext() )
    {
      ru.novosoft.uml.foundation.core.MGeneralization g = ( ru.novosoft.uml.foundation.core.MGeneralization ) i.next();
      rc.add( g.getChild() );
    }
    return rc;
  }


  /**
   *  get parents for GeneralizableElement
   *
   * @param  ge  GeneralizableElement
   * @return     parents
   * @since      0.0.2
   */
  public static Set getParents( MGeneralizableElement ge )
  {
    HashSet rc = new HashSet();
    Iterator i = ge.getGeneralization().iterator();
    while ( i.hasNext() )
    {
      ru.novosoft.uml.foundation.core.MGeneralization g = ( ru.novosoft.uml.foundation.core.MGeneralization ) i.next();
      rc.add( g.getParent() );
    }
    return rc;
  }


  /**
   *  Gets the Model for model element
   *
   * @param  me  Description of Parameter
   * @return     model or null
   * @since      0.0.2
   */
  public static MModel getModel( MModelElement me )
  {
    if ( me instanceof MModel )
    {
      return ( MModel ) me;
    }
    MModelElement rc = ( MModelElement ) me.mdfGetOwner();
    if ( rc == null )
    {
      return null;
    }
    return getModel( rc );
  }


  /**
   *  Gets tagged value for model element
   *
   * @param  me   model element
   * @param  key  key for tagged value
   * @return      value for tagged value or null
   * @since       0.0.2
   */
  public static String getTaggedValue( MModelElement me, String key )
  {
    return getTaggedValue( me, key, null );
  }


  /**
   *  Gets tagged value for model element
   *
   * @param  me        model element
   * @param  key       key for tagged value
   * @param  defValue  default value
   * @return           value for tagged value or default value
   * @since            0.0.2
   */
  public static String getTaggedValue( MModelElement me, String key, String defValue )
  {
    MTaggedValue tv = lookUpTaggedValue( me,key );
    if ( tv == null )
    {
      return defValue;
    }
    return tv.getValue();
  }


  /**
   *  check if model element is a template
   *
   * @param  me  model element
   * @return     true if template
   * @since      0.0.2
   */
  public static boolean isTemplate( MModelElement me )
  {
    return me.getTemplateParameter().size() > 0;
  }


  /**
   *  check if model element is an instantiation of template
   *
   * @param  me  model element
   * @return     true if instantiation
   * @since      0.0.2
   */
  public static boolean isInstantiation( MModelElement me )
  {
    Iterator i = me.getClientDependency().iterator();
    while ( i.hasNext() )
    {
      if ( i.next() instanceof MBinding )
      {
        return true;
      }
    }
    return false;
  }


  /**
   *  get opposite association end
   *
   * @param  ae  an assoication end
   * @return     opposite end
   * @since      0.0.2
   */
  public static MAssociationEnd getOppositeEnd( MAssociationEnd ae )
  {
    ArrayList aes = new ArrayList( ae.getAssociation().getConnection() );
    if ( aes.size() != 2 )
    {
      throw new IllegalArgumentException( "This method can be only called if association is binary" );
    }
    aes.remove( ae );
    return ( MAssociationEnd ) aes.get( 0 );
  }


  /**
   *  Gets the UML class name for model element
   *
   * @param  me  model element
   * @return     UML class name
   * @since      0.0.2
   */
  public static String getUMLClassName( MModelElement me )
  {
    String cnm = me.mdfGetInterfaceClass().getName();
    int pos = cnm.lastIndexOf( '.' );
    if ( pos == -1 )
    {
      throw new IllegalStateException( "wrong class was passed: " + cnm );
    }
    return cnm.substring( pos + 2 );
  }


  /**
   *  Gets stereotype for model element
   *
   * @param  me  model element
   * @return     stereotype
   * @since      0.0.2
   */
  public static MStereotype getStereotype( MModelElement me )
  {
    MDFRepository r = me.mdfGetRepository();
    MAStereotypeExtendedElement a = ( MAStereotypeExtendedElement ) r.getMetaObject( MAStereotypeExtendedElement.class );
    return a.getStereotype( me );
  }


  /**
   *  remove tagged value
   *
   * @param  key  key for tagged value
   * @param  me   Description of Parameter
   * @since       0.0.2
   */
  public static void removeTaggedValue( MModelElement me, String key )
  {
    MTaggedValue tv = lookUpTaggedValue( me,key );
    if ( null != tv )
    {
      tv.mdfRemove();
    }
  }


  /**
   *  show model eleemnt as diplay string
   *
   * @param  me  model element
   * @return     display string
   * @since      0.0.2
   */
  public static String toDisplayString( MModelElement me )
  {
    String s = me.getName();
    if ( null != s )
    {
      return getUMLClassName( me ) + ": " + s;
    }
    return "anon " + getUMLClassName( me );
  }


  /**
   *  look up model element in namespace
   *
   * @param  ns    namespace
   * @param  name  name to look up
   * @return       found element or null
   * @since 0.0.2
   */
  public static MModelElement lookup( MNamespace ns, String name )
  {
    int idx = name.indexOf( "::" );
    if ( idx != -1 )
    {
      String nm;
      nm = name.substring( 0, idx );
      MModelElement e = lookup(ns, nm );
      if ( e == null || !( e instanceof MNamespace ) )
      {
        return null;
      }
      MNamespace fns = ( MNamespace ) e;
      nm = name.substring( idx + 2 );
      return lookup(fns, nm );
    }
    Iterator i = ns.getOwnedElement().iterator();
    while ( i.hasNext() )
    {
      MModelElement e = ( MModelElement ) i.next();
      if ( name.equals( e.getName() ) )
      {
        return e;
      }
    }
    return null;
  }


  /**
   *  find tagged value by name
   *
   * @param  me   model element
   * @param  key  key for tagged value
   * @return      tagged value with name equals tag
   * @since       0.0.2
   */
  private static MTaggedValue lookUpTaggedValue( MModelElement me, String key )
  {
    MDFRepository r = me.mdfGetRepository();
    MAModelElementTaggedValue a = ( MAModelElementTaggedValue ) r.getMetaObject( MAModelElementTaggedValue.class );
    Iterator i = a.getTaggedValue( me ).iterator();
    while ( i.hasNext() )
    {
      MTaggedValue tv = ( MTaggedValue ) i.next();
      if ( key.equals( tv.getTag() ) )
      {
        return tv;
      }
    }
    return null;
  }
}


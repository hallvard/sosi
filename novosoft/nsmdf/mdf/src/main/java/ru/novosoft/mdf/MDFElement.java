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

package ru.novosoft.mdf;

import java.util.Set;

/**
 *  base metadata element type that concentrate functionality that is needed by
 *  generic repositories. Method (except listeners) are prefixed with mdf to
 *  avoid name clashes with some common names in metamodels.
 *
 * @author    const
 * @since     0.0.1
 */
public interface MDFElement
{
  /**
   *  get owner of element
   *
   * @return    owner of element or null if element is not owned
   * @since     0.0.1
   */
  MDFElement mdfGetOwner();


  /**
   *  get owner attibute. returned attribute name could be used in reflection
   *  API.
   *
   * @return    an attribute
   * @since     0.0.1
   */
  String mdfGetOwnerAttribute();


  /**
   *  Get repository for model element
   *
   * @return    repository for model element.
   * @since     0.0.1
   */
  MDFRepository mdfGetRepository();


  /**
   *  get interface class for this object. This interface class was passed to
   *  repository when object were created.
   *
   * @return    intefacese class
   * @since     0.0.1
   */
  Class<?> mdfGetInterfaceClass();


  /**
   *  get all elements that are owned by this element.
   *
   * @return    elements that are owned by this element
   * @since     0.0.1
   */
  public Set<MDFElement> mdfGetElementContents();


  /**
   *  remove element from the model. this method will also remove all owned
   *  elements
   *
   * @since    0.0.1
   */
  public void mdfRemove();


  /**
   *  check if object was removed from repository
   *
   * @return    true, if object were removed
   * @since     0.0.1
   */
  public boolean mdfIsRemoved();


  /**
   *  add listener to this element
   *
   * @param  l  listener to add
   * @since     0.0.1
   */
  public void addElementListener( MDFElementListener l );


  /**
   *  remove listener from this element
   *
   * @param  l  listener to remove
   * @since     0.0.1
   */
  public void removeElementListener( MDFElementListener l );


  // UUID support

  /**
   *  get UUID for element
   *
   * @return    UUID
   * @since     0.0.1
   */
  public String mdfGetUUID();


  /**
   *  set UUID for element. this method could be called only once.
   *
   * @param  uuid  value for uuid
   * @since        0.0.1
   */
  public void mdfSetUUID( String uuid );


  // reflective API
  /**
   *  get value for feature
   *
   * @param  feature  an name of reference or attribute
   * @return          value of feature
   * @since           0.0.1
   */
  public Object mdfGetValue( String feature );


  /**
   *  set value for feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      new value
   * @since           0.0.1
   */
  public void mdfSetValue( String feature, Object obj );


  /**
   *  add value to feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      object to add
   * @since           0.0.1
   */
  public void mdfAddValue( String feature, Object obj );


  /**
   *  remove value for feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      object to remove
   * @since           0.0.1
   */
  public void mdfRemoveValue( String feature, Object obj );


  /**
   *  get value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @return          a value at position
   * @since           0.0.1
   */
  public Object mdfGetValueAt( String feature, int pos );


  /**
   *  set value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @param  obj      object to set
   * @since           0.0.1
   */
  public void mdfSetValueAt( String feature, int pos, Object obj );


  /**
   *  add value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @param  obj      object to remove
   * @since           0.0.1
   */
  public void mdfAddValueAt( String feature, int pos, Object obj );


  /**
   *  remove value at postion
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      Description of Parameter
   * @since           0.0.1
   */
  public void mdfRemoveValueAt( String feature, int pos );

}


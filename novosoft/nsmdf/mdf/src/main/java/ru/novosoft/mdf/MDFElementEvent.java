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
import java.util.*;

/**
 *  event that notify about changes in the repository
 *
 * @author    const
 * @since     0.0.1
 */

public final class MDFElementEvent extends java.util.EventObject
{

  /**
   *  name of the feature
   *
   * @since    0.0.1
   */
  String name;
  /**
   *  type of the event
   *
   * @since    0.0.1
   */
  int type;
  /**
   *  old value of the feature
   *
   * @since    0.0.1
   */
  Object oldValue;
  /**
   *  new value of the feature
   *
   * @since    0.0.1
   */
  Object newValue;
  /**
   *  added value
   *
   * @since    0.0.1
   */
  Object addedValue;
  /**
   *  removed value
   *
   * @since    0.0.1
   */
  Object removedValue;
  /**
   *  position
   *
   * @since    0.0.1
   */
  int position;
  /**
   *  this model element have been removed
   *
   * @since    0.0.1
   */
  public final static int ELEMENT_REMOVED = 0;
  /**
   *  this model element have been created
   *
   * @since    0.0.1
   */
  public final static int ELEMENT_CREATED = 1;
  /**
   *  property have been changed
   *
   * @since    0.0.1
   */
  public final static int PROPERTY_SET = 2;
  /**
   *  item have been added to property
   *
   * @since    0.0.1
   */
  public final static int ITEM_ADDED = 5;
  /**
   *  item have beed removed from property
   *
   * @since    0.0.1
   */
  public final static int ITEM_REMOVED = 6;
  /**
   *  item have been set at position at property
   *
   * @since    0.0.1
   */
  public final static int ITEM_SET_AT = 7;
  /**
   *  item have beed at added at position
   *
   * @since    0.0.1
   */
  public final static int ITEM_ADDED_AT = 8;
  /**
   *  item have been removed at positions
   *
   * @since    0.0.1
   */
  public final static int ITEM_REMOVED_AT = 10;


  /**
   *  Constructor for the MDFElementEvent object
   *
   * @param  e     raiser of event
   * @param  type  type of event
   * @since        0.0.1
   */
  public MDFElementEvent( MDFElement e, int type )
  {
    this( e, null, type, null, null, null, null, -1 );
  }


  /**
   *  Constructor for the MDFElementEvent object
   *
   * @param  e       raiser of event
   * @param  name    name of feature
   * @param  type    type of event
   * @param  oldVal  old value of the feature
   * @param  newVal  new value of the feature
   * @since          0.0.
   */
  public MDFElementEvent( MDFElement e, String name, int type, Object oldVal, Object newVal )
  {
    this( e, name, type, oldVal, newVal, null, null, -1 );
  }


  /**
   *  Constructor for the MDFElementEvent object
   *
   * @param  e        raiser of event
   * @param  name     name of feature
   * @param  type     type of event
   * @param  newVal   new value of the feature
   * @param  added    added element
   * @param  removed  removed element
   * @since           0.0.1
   */
  public MDFElementEvent( MDFElement e, String name, int type, Collection<?> newVal, Object added, Object removed )
  {
    this( e, name, type, null, newVal, added, removed, -1 );
  }


  /**
   *  Constructor for the MDFElementEvent object
   *
   * @param  e        raiser of event
   * @param  name     name of feature
   * @param  type     type of event
   * @param  newVal   new value of the feature
   * @param  added    added element
   * @param  removed  removed element
   * @param  pos      position
   * @since           0.0.1
   */
  public MDFElementEvent( MDFElement e, String name, int type, Collection<?> newVal, Object added, Object removed, int pos )
  {
    this( e, name, type, null, newVal, added, removed, pos );
  }


  /**
   *  Constructor for the MDFElementEvent object
   *
   * @param  e        raiser of event
   * @param  newVal   new value of the feature
   * @param  oldVal   old value of the feature
   * @param  added    added element
   * @param  removed  removed element
   * @param  pos      position
   * @param  nm       name of feature
   * @param  t        type of enen
   * @since           0.0.1
   */
  public MDFElementEvent( MDFElement e, String nm, int t, Object oldVal, Object newVal, Object added, Object removed, int pos )
  {
    super( e );
    type = t;
    name = nm;
    oldValue = oldVal;
    newValue = newVal;
    addedValue = added;
    removedValue = removed;
    position = pos;
  }


  /**
   *  Gets name of feature
   *
   * @return    name of feature
   * @since     0.0.1
   */
  public String getName()
  {
    return name;
  }


  /**
   *  Gets type of event
   *
   * @return    type of event
   * @since     0.0.1
   */
  public int getType()
  {
    return type;
  }


  /**
   *  Gets OldValue of feature
   *
   * @return    old value
   * @since     0.0.1
   */
  public Object getOldValue()
  {
    return oldValue;
  }


  /**
   *  Gets the New Value
   *
   * @return    New Value
   * @since     0.0.1
   */
  public Object getNewValue()
  {
    return newValue;
  }


  /**
   *  Gets the Added Value
   *
   * @return    Added Value
   * @since     0.0.1
   */
  public Object getAddedValue()
  {
    return addedValue;
  }


  /**
   *  Gets Removed Value
   *
   * @return    Removed value
   * @since     0.0.1
   */
  public Object getRemovedValue()
  {
    return removedValue;
  }


  /**
   *  Gets Position
   *
   * @return    Position value
   * @since     0.0.1
   */
  public int getPosition()
  {
    return position;
  }

}


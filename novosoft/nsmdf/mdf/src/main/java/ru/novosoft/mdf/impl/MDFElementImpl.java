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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.MDFElementEvent;
import ru.novosoft.mdf.MDFElementListener;
import ru.novosoft.mdf.MDFRepository;

/**
 *  Base class for implmentations of model elements
 *
 * @author    const
 * @author    dida
 * @author    kamensky
 * @since     0.0.1
 */
public abstract class MDFElementImpl implements MDFElement, java.io.Serializable
{
  /**
   *  Repository to which model element belong
   *
   * @since
   */
  private MDFRepositoryImpl repository;
  /**
   *  uuid
   *
   * @since    0.0.1
   */
  private String _uuid = null;
  /**
   *  if this field is true, then object is in removed state.
   *
   * @since    0.0.1
   */
  private boolean removed = false;
  /**
   *  list of listeners for model element
   *
   * @since    0.0.1
   */
  private List<MDFElementListener> listeners = new ArrayList<>();
  /**
   *  proxy for listeners, if this is not null list of listeners is used
   *  somewhere and shoul be copied on modification.
   *
   * @since    0.0.1
   */
  private List<MDFElementListener> listeners_ucopy = null;
  /**
   *  owner of element
   *
   * @since    0.0.1
   */
  private MDFElement mdfElementOwner = null;
  /**
   *  attritube or reference name that own this element
   *
   * @since    0.0.1
   */
  private String mdfElementOwnerAttr = null;
  /**
   *  remove method. needed for undo/redo
   *
   * @since    0.0.1
   */
  private static Method remove_method = mdfGetMethod0( MDFElementImpl.class, "internalRedoRemove" );
  /**
   *  recover method. needed for undo/redo
   *
   * @since    0.0.1
   */
  private static Method recover_method = mdfGetMethod0( MDFElementImpl.class, "internalUndoRemove" );
  /**
   *  Utility constant of zero sized array
   *
   * @since    0.0.1
   */
  private final static Object OBJ0[] = new Object[0];


  /**
   *  Constructor for the MDFElementImpl object
   *
   * @param  r  Description of Parameter
   * @since
   */
  protected MDFElementImpl( MDFRepositoryImpl r )
  {
    repository = r;
    repository.addRoot( this );
    fireCreated();
    logCreate();
  }


  /**
   *  get value for feature
   *
   * @param  feature  an name of reference or attribute
   * @return          value of feature
   * @since           0.0.1
   */
  public Object mdfGetValue( String feature )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  set value for feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      new value
   * @since           0.0.1
   */
  public void mdfSetValue( String feature, Object obj )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  add value to feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      object to add
   * @since           0.0.1
   */
  public void mdfAddValue( String feature, Object obj )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  remove value for feature
   *
   * @param  feature  an name of reference or attribute
   * @param  obj      object to remove
   * @since           0.0.1
   */
  public void mdfRemoveValue( String feature, Object obj )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  get value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @return          a value at position
   * @since           0.0.1
   */
  public Object mdfGetValueAt( String feature, int pos )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  set value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @param  obj      object to set
   * @since           0.0.1
   */
  public void mdfSetValueAt( String feature, int pos, Object obj )
  {

    throw new IllegalArgumentException( feature );
  }


  /**
   *  add value at position
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      position
   * @param  obj      object to remove
   * @since           0.0.1
   */
  public void mdfAddValueAt( String feature, int pos, Object obj )
  {

    throw new IllegalArgumentException( feature );
  }


  /**
   *  remove value at postion
   *
   * @param  feature  an name of reference or attribute
   * @param  pos      Description of Parameter
   * @since           0.0.1
   */
  public void mdfRemoveValueAt( String feature, int pos )
  {
    throw new IllegalArgumentException( feature );
  }


  /**
   *  get type of feature with specified key. for collection features it returns
   *  interface class.
   *
   * @param  k  name of the feature
   * @return    java type of feature
   * @since     0.0.1
   */
  public Class<?> mdfGetFeatureType( String k )
  {
    throw new IllegalArgumentException( k );
  }


  /**
   *  get type of element of feature with specified key for collection feature.
   *
   * @param  k  name of the feature
   * @return    java type of feature element
   * @since     0.0.1
   */
  public Class<?> mdfGetFeatureElementType( String k )
  {
    throw new IllegalArgumentException( k );
  }


  /**
   *  get repository for the object
   *
   * @return    an repository
   * @since     0.0.1
   */
  public final MDFRepository mdfGetRepository()
  {
    return repository;
  }

  // UUID support

  /**
   *  get uuid for the object
   *
   * @return    uuid
   * @since     0.0.1
   */
  public String mdfGetUUID()
  {
    return _uuid;
  }


  /**
   *  set uuid for the object. this method could be called only once. all
   *  further tries will fail.
   *
   * @param  uuid  Description of Parameter
   * @since        0.0.1
   */
  public void mdfSetUUID( String uuid )
  {
    if ( null != _uuid )
    {
      throw new IllegalArgumentException( "UUID already assigned" );
    }

    _uuid = uuid;
  }


  /**
   *  check if object was removed
   *
   * @return    true if object have beed removed
   * @since     0.0.1
   */
  public boolean mdfIsRemoved()
  {
    return removed;
  }


  /**
   *  remove element from meta-model
   *
   * @since    0.0.1
   */
  public final void mdfRemove()
  {
    checkExists();
    Set<MDFElement> scheduledForRemove = null;
    operationStarted();
    // first package of events (unreferencing othe objects)
    try
    {
      scheduledForRemove = new HashSet<MDFElement>( mdfGetElementContents() );
      // removing owned objects
      Iterator<MDFElement> i = scheduledForRemove.iterator();
      while ( i.hasNext() )
      {
        MDFElement e = i.next();
        e.mdfRemove();
      }
      cleanup();
      // second package of events (destroying this object)
      internalRedoRemove();
      logRemove();
    }
    finally
    {
      operationFinished();
    }
  }


  /**
   *  undo object removal
   *
   * @since    0.0.1
   */
  public final void internalUndoRemove()
  {
    operationStarted();
    try
    {
      removed = false;
      repository.addRoot( this );
      fireCreated();
    }
    finally
    {
      operationFinished();
    }
  }


  /**
   *  redo object removal
   *
   * @since    0.0.1
   */
  public final void internalRedoRemove()
  {
    operationStarted();
    try
    {
      removed = true;
      repository.removeRoot( this );
      fireRemoved();
    }
    finally
    {
      operationFinished();
    }
  }


  /**
   *  add listener to meta-model element
   *
   * @param  l  an listener
   * @since     0.0.1
   */
  public final synchronized void addElementListener( MDFElementListener l )
  {
    if ( listeners_ucopy != null )
    {
      listeners_ucopy = null;
      listeners = new ArrayList<>( listeners );
    }
    listeners.add( l );
  }


  /**
   *  remove listener from meta-model element
   *
   * @param  l  an listner
   * @since     0.0.1
   */
  public final synchronized void removeElementListener( MDFElementListener l )
  {
    if ( listeners_ucopy != null )
    {
      listeners_ucopy = null;
      listeners = new ArrayList<>( listeners );
    }
    listeners.remove( l );
  }


  /**
   *  set conainer for the element
   *
   * @param  arg   new owner
   * @param  role  new role
   * @since        0.0.1
   */
  public final void mdfSetElementContainer( MDFElement arg, String role )
  {
    if ( null == arg && null == mdfElementOwner )
    {
      throw new RuntimeException( "Attempt to clear ownership of non owned element." );
    }
    if ( null == arg )
    {
      mdfElementOwner = null;
      mdfElementOwnerAttr = null;
      repository.addRoot( this );
      return;
    }
    if ( ( null != mdfElementOwnerAttr ) && !mdfElementOwnerAttr.equals( role ) )
    {
      throw new RuntimeException( "Attempt to set more than one owner for model element." );
    }
    mdfElementOwner = arg;
    mdfElementOwnerAttr = role;
    repository.removeRoot( this );
  }


  /**
   *  get owned elements for this element
   *
   * @return    set of owned elements
   * @since     0.0.1
   */
  public Set<MDFElement> mdfGetElementContents()
  {
    return new HashSet<>();
  }


  /**
   *  get element owner
   *
   * @return    get element owner
   * @since     0.0.1
   */
  public MDFElement mdfGetOwner()
  {
    return mdfElementOwner;
  }


  /**
   *  get owning feature name
   *
   * @return    owning feature for this element
   * @since     0.0.1
   */
  public String mdfGetOwnerAttribute()
  {
    return mdfElementOwnerAttr;
  }


  /**
   *  check if events are needed
   *
   * @return    true if events should be sent
   * @since     0.0.1
   */
  protected final boolean needEvent()
  {
    return listeners.size() > 0 || repository.needEvent();
  }


  /**
   *  check if undo is needed
   *
   * @return    returns true if undo need to be enlisted
   * @since     0.0.1
   */
  protected final boolean needUndo()
  {
    return ( repository.undoManager != null );
  }


  /**
   *  remove all references pointing to thid object.
   *
   * @since    0.0.1
   */
  protected void cleanup()
  {
    MDFElement o = mdfGetOwner();
    if ( o != null )
    {
      String f = mdfGetOwnerAttribute();
      Class<?> fc = mdfGetFeatureType( f );
      if ( Collection.class.isAssignableFrom( fc ) )
      {
        o.mdfRemoveValue( f, this );
      }
      else
      {
        o.mdfSetValue( f, null );
      }
    }
  }


  /**
   *  log property set event (int variant)
   *
   * @param  mdfSetter  setter method
   * @param  vold       old value
   * @param  vnew       new value
   * @since             0.0.1
   */
  protected final void logPropertySet( Method mdfSetter, int vold, int vnew )
  {
    if ( repository.undoManager != null )
    {
      logPropertySet( mdfSetter, Integer.valueOf( vold ), Integer.valueOf( vnew ) );
    }
  }


  /**
   *  log property set (boolean variant)
   *
   * @param  mdfSetter  setter
   * @param  vold       old value
   * @param  vnew       new value
   * @since             0.0.1
   */
  protected final void logPropertySet( Method mdfSetter, boolean vold, boolean vnew )
  {
    if ( repository.undoManager != null )
    {
      logPropertySet( mdfSetter, Boolean.valueOf( vold ), Boolean.valueOf( vnew ) );
    }
  }


  /**
   *  log property set (Object variant)
   *
   * @param  mdfSetter  setter
   * @param  vold       old value
   * @param  vnew       new value
   * @since             0.0.1
   */
  protected final void logPropertySet( Method mdfSetter, Object vold, Object vnew )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, mdfSetter, new Object[]{vold}, mdfSetter, new Object[]{vnew} );
    }
  }


  /**
   *  log item add (for sets and bags)
   *
   * @param  adder    adder
   * @param  remover  remover
   * @param  vobj     object
   * @since           0.0.1
   */
  protected final void logItemAdd( Method adder, Method remover, Object vobj )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, remover, new Object[]{vobj}, adder, new Object[]{vobj} );
    }
  }


  /**
   *  log item remove (for sets and bags)
   *
   * @param  remover  remover
   * @param  adder    adder
   * @param  vobj     objed
   * @since           0.0.1
   */
  protected final void logItemRemove( Method remover, Method adder, Object vobj )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, adder, new Object[]{vobj}, remover, new Object[]{vobj} );
    }
  }


  /**
   *  log items set at
   *
   * @param  mdfSetter  setter at
   * @param  vold       old value
   * @param  vnew       new value
   * @param  pos        position
   * @since             0.0.1
   */
  protected final void logItemSetAt( Method mdfSetter, Object vold, Object vnew, int pos )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, mdfSetter, new Object[]{Integer.valueOf( pos ), vold}, mdfSetter, new Object[]{Integer.valueOf( pos ), vnew} );
    }
  }


  /**
   *  log item add at (list varaiant)
   *
   * @param  adder    adder
   * @param  remover  remover
   * @param  vobj     object
   * @param  pos      position
   * @since           0.0.1
   */
  protected final void logItemAddAt( Method adder, Method remover, Object vobj, int pos )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, remover, new Object[]{Integer.valueOf( pos )}, adder, new Object[]{Integer.valueOf( pos ), vobj} );
    }
  }


  /**
   *  log item remove at
   *
   * @param  remover  remover
   * @param  adder    adder
   * @param  vobj     object
   * @param  pos      position
   * @since           0.0.1
   */
  protected final void logItemRemoveAt( Method remover, Method adder, Object vobj, int pos )
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, adder, new Object[]{Integer.valueOf( pos ), vobj}, remover, new Object[]{Integer.valueOf( pos )} );
    }
  }


  /**
   *  log remove
   *
   * @since    0.0.1
   */
  protected final void logRemove()
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, recover_method, OBJ0, remove_method, OBJ0 );
    }
  }


  /**
   *  log creation
   *
   * @since    0.0.1
   */
  protected final void logCreate()
  {
    if ( repository.undoManager != null )
    {
      repository.enlistUndo( this, remove_method, OBJ0, recover_method, OBJ0 );
    }
  }


  /**
   *  fire property changed event (int variant)
   *
   * @param  attr  attribute
   * @param  vold  old value
   * @param  vnew  new value
   * @since        0.0.1
   */
  protected final void firePropertySet( String attr, int vold, int vnew )
  {
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      firePropertySet( attr, Integer.valueOf( vold ), Integer.valueOf( vnew ) );
    }
  }


  /**
   *  fire property changed event (boolean variant)
   *
   * @param  attr  attribute
   * @param  vold  old value
   * @param  vnew  new value
   * @since        0.0.1
   */
  protected final void firePropertySet( String attr, boolean vold, boolean vnew )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      firePropertySet( attr, Boolean.valueOf( vold ), Boolean.valueOf( vnew ) );
    }
  }


  /**
   *  fire property changed event (object variant)
   *
   * @param  attr  attribute
   * @param  vold  old value
   * @param  vnew  new value
   * @since        0.0.1
   */
  protected final void firePropertySet( String attr, Object vold, Object vnew )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, attr, MDFElementEvent.PROPERTY_SET, vold, vnew ) );
    }
  }


  /**
   *  fire item add
   *
   * @param  role  feature name
   * @param  vold  old collection value
   * @param  vnew  new collection value
   * @param  obj   added object
   * @since        0.0.1
   */
  protected final void fireItemAdd( String role, Collection<?> vold, Collection<?> vnew, Object obj )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, role, MDFElementEvent.ITEM_ADDED, vold, vnew, obj, null, -1 ) );
    }
  }


  /**
   *  fire item removed
   *
   * @param  role  feature name
   * @param  vold  old collection value
   * @param  vnew  new collection value
   * @param  obj   removed object
   * @since        0.0.1
   */
  protected final void fireItemRemove( String role, Collection<?> vold, Collection<?> vnew, Object obj )
  {
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, role, MDFElementEvent.ITEM_REMOVED, vold, vnew, null, obj, -1 ) );
    }
  }


  /**
   *  fire item added at
   *
   * @param  role  feature name
   * @param  vold  old collection value
   * @param  vnew  new collection value
   * @param  obj   added object
   * @param  pos   position
   * @since        0.0.1
   */
  protected final void fireItemAddAt( String role, List<?> vold, List<?> vnew, Object obj, int pos )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, role, MDFElementEvent.ITEM_ADDED_AT, vold, vnew, obj, null, pos ) );
    }
  }


  /**
   *  fire item removed at
   *
   * @param  role  feature name
   * @param  vold  old collection value
   * @param  vnew  new collection value
   * @param  obj   removed object
   * @param  pos   position
   * @since        0.0.1
   */
  protected final void fireItemRemoveAt( String role, List<?> vold, List<?> vnew, Object obj, int pos )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, role, MDFElementEvent.ITEM_REMOVED_AT, vold, vnew, null, obj, pos ) );
    }
  }


  /**
   *  fire item set at
   *
   * @param  role  feature name
   * @param  vold  old collection value
   * @param  vnew  new collection value
   * @param  iold  old value at position
   * @param  inew  new value at position
   * @param  pos   position
   * @since        0.0.1
   */
  protected final void fireItemSetAt( String role, List<?> vold, List<?> vnew, Object iold, Object inew, int pos )
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, role, MDFElementEvent.ITEM_SET_AT, vold, vnew, inew, iold, pos ) );
    }
  }


  /**
   *  idicate start of modification operation
   *
   * @since    0.0.1
   */
  protected void operationStarted()
  {
    repository.operationStarted();
  }


  /**
   *  indicate end of modification operation
   *
   * @since    0.0.1
   */
  protected void operationFinished()
  {
    repository.operationFinished();
  }


  /**
   *  check if item exists
   *
   * @since    0.0.1
   */
  protected final void checkExists()
  {
    if ( removed )
    {
      throw new IllegalStateException( "object have been removed." );
    }
  }


  /**
   *  get listeners for the object
   *
   * @return    list of listeners
   * @since     0.0.1
   */
  final synchronized List<MDFElementListener> mdfGetElementListeners()
  {
    if ( null == listeners_ucopy )
    {
      listeners_ucopy = ucopy( listeners );
    }

    return listeners_ucopy;
  }


  /**
   *  fire event when element was removed from repository
   *
   * @since    0.0.1
   */
  private void fireRemoved()
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, MDFElementEvent.ELEMENT_REMOVED ) );
    }
  }


  /**
   *  fire event when element were created in the repository
   *
   * @since    0.0.1
   */
  private void fireCreated()
  {
    //System.out.println("firing ...");
    if ( repository.event_policy != MDFRepository.EVENT_POLICY_DISABLED )
    {
      fireEvent( new MDFElementEvent( this, MDFElementEvent.ELEMENT_CREATED ) );
    }
  }


  /**
   *  fire event
   *
   * @param  evt  event to fire
   * @since       0.0.1
   */
  private void fireEvent( MDFElementEvent evt )
  {
    repository.scheduleEvent( evt );
  }


  /**
   *  find difference between bags
   *
   * @param  a  first bag
   * @param  b  second bat
   * @return    all elements in the first bag a that absent in bag b
   * @since     0.0.1
   */
  protected static <T> Collection<T> bagdiff( Collection<T> a, Collection<T> b )
  {
    List<T> rc = new ArrayList<T>( a );
    Iterator<T> i = b.iterator();
    while ( i.hasNext() )
    {
      rc.remove( i.next() );
    }
    return rc;
  }


  /**
   *  find differenct between sets
   *
   * @param  a  first set
   * @param  b  second set
   * @return    a w/o elements in the secon set
   * @since     0.0.1
   */
  protected static <T> Set<T> bagdiff( Set<T> a, Set<T> b )
  {
    HashSet<T> rc = new HashSet<T>( a );
    rc.removeAll( b );
    return rc;
  }


  /**
   *  make value copy of bag
   *
   * @param  col  collection to copy
   * @return      copy of bag
   * @since       0.0.1
   */
  protected static <T> Collection<T> scopy( Collection<T> col )
  {
    return new ArrayList<T>( col );
  }


  /**
   *  return value copy of list
   *
   * @param  col  list to copy
   * @return      copied list
   * @since       0.0.1
   */
  protected static <T> List<T> scopy( List<T> col )
  {
    return new ArrayList<T>( col );
  }


  /**
   *  value copy of the set
   *
   * @param  col  set to copy
   * @return      copy of set
   * @since       0.0.1
   */
  protected static <T> Set<T> scopy( Set<T> col )
  {
    return new HashSet<T>( col );
  }


  /**
   *  create unmodifiable proxy of bag
   *
   * @param  col  bat
   * @return      unmodifiable proxy of bag
   * @since       0.0.1
   */
  protected static <T> Collection<T> ucopy( Collection<T> col )
  {
    return Collections.unmodifiableCollection( col );
  }


  /**
   *  create unmodifiable proxy of set
   *
   * @param  col  bat
   * @return      unmodifiable proxy of set
   * @since       0.0.1
   */
  protected static <T> Set<T> ucopy( Set<T> col )
  {
    return Collections.unmodifiableSet( col );
  }


  /**
   *  create unmodifiable proxy of list
   *
   * @param  col  bat
   * @return      unmodifiable proxy of list
   * @since       0.0.1
   */
  protected static <T> List<T> ucopy( List<T> col )
  {
    return Collections.unmodifiableList( col );
  }


  /**
   *  get method with no parameters
   *
   * @param  c     class
   * @param  name  name of method
   * @return       method
   * @since        0.0.1
   */
  protected static Method mdfGetMethod0( Class<?> c, String name )
  {
    return mdfGetMethod( c, name, new Class[0] );
  }


  /**
   *  get method with one parameter
   *
   * @param  c      class
   * @param  name   name of method
   * @param  param  class of paramter
   * @return        method
   * @since         0.0.1
   */
  protected static Method mdfGetMethod1( Class<?> c, String name, Class<?> param )
  {
    return mdfGetMethod( c, name, new Class[]{param} );
  }


  /**
   *  get method with two parameters
   *
   * @param  c       class
   * @param  name    name of method
   * @param  param1  class of paramter 1
   * @param  param2  Description of Parameter
   * @return         method
   * @since          0.0.1
   */
  protected static Method mdfGetMethod2( Class<?> c, String name, Class<?> param1, Class<?> param2 )
  {
    return mdfGetMethod( c, name, new Class[]{param1, param2} );
  }


  /**
   *  get method for class
   *
   * @param  c       class
   * @param  name    name of methods
   * @param  params  array of paramter classes
   * @return         method
   * @since          0.0.1
   */
  private static Method mdfGetMethod( Class<?> c, String name, Class<?> params[] )
  {
    try
    {
      return c.getDeclaredMethod( name, params );
    }
    catch ( Exception ex )
    {
      System.err.println( "initalization of " + c.getName() + " failes (" + name + ")" );
      return null;
    }
  }
}

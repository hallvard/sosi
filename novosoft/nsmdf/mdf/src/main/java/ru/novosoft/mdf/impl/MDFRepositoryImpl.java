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
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TooManyListenersException;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.MDFElementEvent;
import ru.novosoft.mdf.MDFElementListener;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.undo.MDFUndoManager;
import ru.novosoft.mdf.undo.MDFUndoableAction;

/**
 *  MDFRepository base class
 *
 * @author    const
 * @author    kamesky
 * @author    dida
 * @since     0.0.1
 */
public abstract class MDFRepositoryImpl implements MDFRepository
{
  /**
   *  current undo manager for repository
   *
   * @since    0.0.1
   */
  MDFUndoManager undoManager = null;
  /**
   *  current event policy for repository
   *
   * @since    0.0.1
   */
  int event_policy = EVENT_POLICY_DISABLED;

  /**
   *  depth cound for operations
   *
   * @since    0.0.1
   */
  int operationDepthCount = 0;
  /**
   *  list of listeners for model element
   *
   * @since    0.0.2
   */
  private List<MDFElementListener> listeners = new ArrayList<>();
  /**
   *  proxy for listeners, if this is not null list of listeners is used
   *  somewhere and shoul be copied on modification.
   *
   * @since    0.0.2
   */
  private List<MDFElementListener> listeners_ucopy = null;
  /**
   *  set of root objects
   *
   * @since    0.0.1
   */
  private HashSet<MDFElement> roots = new HashSet<>();
  /**
   *  list of pending events
   *
   * @since    0.0.1
   */
  private ArrayList<MDFElementEvent> events = new ArrayList<>();


  /**
   *  Constructor for the MDFRepositoryImpl object
   *
   * @since    0.0.1
   */
  protected MDFRepositoryImpl()
  {
  }


  /**
   *  Sets the event policy for the MDFRepositoryImpl
   *
   * @param  policy  The new event policy value
   * @since          0.0.1
   */
  public void setEventPolicy( int policy )
  {
    if ( event_policy != EVENT_POLICY_DISABLED &&
        policy == EVENT_POLICY_DISABLED &&
        events.size() != 0 )
    {
      events = new ArrayList<>();
    }
    event_policy = policy;
  }


  /**
   *  Gets the event policy attribute of the MDFRepositoryImpl
   *
   * @return    event policy value
   * @since     0.0.1
   */
  public int getEventPolicy()
  {
    return event_policy;
  }


  /**
   *  Gets the Roots attribute of the MDFRepositoryImpl object
   *
   * @return    The Roots value
   * @since     0.0.1
   */
  public Set<MDFElement> getRoots()
  {
    return Collections.unmodifiableSet( roots );
  }


  /**
   *  add undo manager to repository
   *
   * @param  um                             new undo manager
   * @exception  TooManyListenersException  thrown when undo manager is already
   *      installed.
   * @since                                 0.0.1
   */
  public void addUndoManager( MDFUndoManager um ) throws TooManyListenersException
  {
    if ( um != null && undoManager != null )
    {
      throw new TooManyListenersException( "only one undo manager is allowed" );
    }
    undoManager = um;
  }


  /**
   *  remove undo manager.
   *
   * @param  um  undo manager to be removed
   * @since      0.0.1
   */
  public void removeUndoManager( MDFUndoManager um )
  {
    if ( um == undoManager )
    {
      undoManager = null;
    }
  }


  /**
   *  flush events in the repository
   *
   * @since    0.0.1
   */
  public void flushEvents()
  {
    do
    {
      List<MDFElementEvent> old = events;
      events = new ArrayList<>();

      Iterator<MDFElementEvent> i = old.iterator();
      while ( i.hasNext() )
      {
        MDFElementEvent evt = i.next();
        MDFElementImpl e = ( MDFElementImpl ) evt.getSource();

        for ( int c = 0; c < 2; c++ )
        {
          Iterator<MDFElementListener> j;
          if ( c == 0 )
          {
            j = e.mdfGetElementListeners().iterator();
          }
          else
          {
            j = mdfGetElementListeners().iterator();
          }
          while ( j.hasNext() )
          {
            try
            {
              MDFElementListener l = ( MDFElementListener ) j.next();
              switch ( evt.getType() )
              {
                case MDFElementEvent.ELEMENT_REMOVED:
                  l.removed( evt );
                  break;
                case MDFElementEvent.ELEMENT_CREATED:
                  l.created( evt );
                  break;
                case MDFElementEvent.PROPERTY_SET:
                  l.propertySet( evt );
                  break;
                case MDFElementEvent.ITEM_ADDED_AT:
                case MDFElementEvent.ITEM_ADDED:
                  l.itemAdded( evt );
                  break;
                case MDFElementEvent.ITEM_REMOVED:
                case MDFElementEvent.ITEM_REMOVED_AT:
                  l.itemRemoved( evt );
                  break;
                case MDFElementEvent.ITEM_SET_AT:
                  l.itemSet( evt );
                  break;
                default:
                  System.err.println( "bad event: " + evt.getType() );
              }
            }
            catch ( Exception ex )
            {
            }
          }
        }
      }
    } while ( events.size() != 0 );
  }



  /**
   *  add listener to rempository
   *
   * @param  l  an listener
   * @since     0.0.2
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
   *  remove listener from repository
   *
   * @param  l  an listner
   * @since     0.0.2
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
   *  check if events are needed for repository
   *
   * @return    true if events should be sent
   * @since     0.0.2
   */
  protected final boolean needEvent()
  {
    return listeners.size() > 0;
  }


  /**
   *  get listeners for repository
   *
   * @return    repository listeners
   * @since     0.0.2
   */
  final synchronized List<MDFElementListener> mdfGetElementListeners()
  {
    if ( null == listeners_ucopy )
    {
      listeners_ucopy = Collections.unmodifiableList( listeners );
    }

    return listeners_ucopy;
  }


  /**
   *  Adds a root to the object
   *
   * @param  e  root object to be added
   * @since     0.0.1
   */
  final void addRoot( MDFElement e )
  {
    roots.add( e );
  }


  /**
   *  remove root object
   *
   * @param  e  object to remove
   * @since     0.0.1
   */
  final void removeRoot( MDFElement e )
  {
    roots.remove( e );
  }


  /**
   *  enlist undo action
   *
   * @param  e   element that enlists undo
   * @param  um  undo method
   * @param  ua  undo arguments
   * @param  rm  redo method
   * @param  ra  redo arguments
   * @since      0.0.1
   */
  void enlistUndo( MDFElement e, Method um, Object ua[], Method rm, Object ra[] )
  {
    undoManager.enlistUndo( new MethodUndoAction( e, um, ua, rm, ra ) );
  }


  /**
   *  call of this method indicate start of modification operation
   *
   * @since    0.0.1
   */
  final void operationStarted()
  {
    operationDepthCount++;
  }


  /**
   *  call of this method idicate end of operations
   *
   * @since    0.0.1
   */
  final void operationFinished()
  {
    operationDepthCount--;
    if ( operationDepthCount == 0 && event_policy == EVENT_POLICY_IMMEDIATE )
    {
      flushEvents();
    }
  }


  /**
   *  shedule event
   *
   * @param  e  shelule event to be delivered
   * @since
   */
  void scheduleEvent( MDFElementEvent e )
  {
    events.add( e );
  }


  /**
   *  This is method undo action that is used by this repostiory implmentation
   *
   * @author    const
   * @since     0.0.1
   */
  static class MethodUndoAction implements MDFUndoableAction
  {
    /**
     *  object that is able to undo or to redo changes
     *
     * @since    0.0.1
     */
    Object obj;
    /**
     *  undo method
     *
     * @since    0.0.1
     */
    Method undoMethod;
    /**
     *  undo arguments
     *
     * @since    0.0.1
     */
    Object undoArgs[];
    /**
     *  redo method
     *
     * @since    0.0.1
     */
    Method redoMethod;
    /**
     *  redo arguments
     *
     * @since    0.0.1
     */
    Object redoArgs[];


    /**
     *  Constructor for the MethodUndoAction object
     *
     * @param  o   object that is able to undo or to redo changes
     * @param  um  undo method
     * @param  ua  undo arguments
     * @param  rm  redo method
     * @param  ra  redo arguments
     * @since      0.0.1
     */
    MethodUndoAction( Object o, Method um, Object ua[],
        Method rm, Object ra[] )
    {
      obj = o;
      undoMethod = um;
      undoArgs = ua;
      redoMethod = rm;
      redoArgs = ra;
    }


    /**
     *  print debug information
     *
     * @return    debug info for the object
     * @since     0.0.1
     */
    public String toString()
    {
      return "Undo " + undoMethod + " Redo " + redoMethod;
    }


    /**
     *  undo changes
     *
     * @since    0.0.1
     */
    public void undo()
    {
      try
      {
        undoMethod.invoke( obj, undoArgs );
      }
      catch ( Exception ex )
      {
        throw new IllegalStateException( "invalid undo object" );
      }
    }


    /**
     *  redo changes
     *
     * @since    0.0.1
     */
    public void redo()
    {
      try
      {
        redoMethod.invoke( obj, redoArgs );
      }
      catch ( Exception ex )
      {
        throw new IllegalStateException( "invalid undo object" );
      }
    }
  }
}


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
import java.util.TooManyListenersException;
import ru.novosoft.mdf.meta.MDFMetaObject;
import ru.novosoft.mdf.undo.MDFUndoManager;
import ru.novosoft.mdf.xmi.XMIReader;
import ru.novosoft.mdf.xmi.XMIWriter;

/**
 *  Meta Data repository. This class contains operations that allow to work with
 *  meta data repositories.
 *
 * @author    const
 * @since     0.0.1
 */
public interface MDFRepository
{
  /**
   *  create object for interface class
   *
   * @param  interfaceClass  interface class
   * @return                 object that implemets that interface
   * @since                  0.0.1
   */
  public MDFElement create( Class<?> interfaceClass );


  /**
   *  Gets MetaObject for repository. Lifecycle of metaobject is not currently
   *  defined. Only assoication objects are now supported.
   *
   * @param  interfaceClass  interface class for meta object
   * @return                 created metaobject
   * @since                  0.0.1
   */
  public MDFMetaObject getMetaObject( Class<?> interfaceClass );


  /**
   *  Gets root objects for repository. This objects will be roots in the XMI.
   *  Root objects are objects that are not owned by any other object.
   *
   * @return    set of the root objects
   * @since     0.0.1
   */
  public Set<MDFElement> getRoots();


  /**
   *  this constant could be used to set event policy on repository. it disables
   *  events.
   *
   * @since    0.0.1
   */
  public final static int EVENT_POLICY_DISABLED = 0;
  /**
   *  this constant could be used to set event policy on repository. it will
   *  make events to be sent as soon as repository will be in consistent state
   *  during changes.
   *
   * @since    0.0.1
   */
  public final static int EVENT_POLICY_IMMEDIATE = 1;


  /**
   *  Sets the event policy for MDFRepository
   *
   * @param  policy  new event policy
   * @since          0.0.1
   */
  public void setEventPolicy( int policy );


  /**
   *  Adds undo listenter to repository. There could be only one undo listerner.
   *
   * @param  um                             new undo manager
   * @exception  TooManyListenersException  thown if undo manager is already
   *      installed
   * @since                                 0.0.1
   */
  public void addUndoManager( MDFUndoManager um ) throws TooManyListenersException;


  /**
   *  remove undo manger from repository
   *
   * @param  um  undo manager to remove
   * @since      0.0.1
   */
  public void removeUndoManager( MDFUndoManager um );


  /**
   *  get XMI reader that could be used with this repository.
   *
   * @param  xmiVersion  version for file
   * @return             XMIReader
   * @since              0.0.1
   */
  public XMIReader getXMIReader( String xmiVersion );


  /**
   *  get XMI writer that could be used with this repository.
   *
   * @param  xmiVersion  version for file
   * @return             XMIWriter
   * @since              0.0.1
   */
  public XMIWriter getXMIWriter( String xmiVersion );


  /**
   *  add listener to all events in for all elements in the repository
   *
   * @param  l  listener to add
   * @since     0.0.2
   */
  public void addElementListener( MDFElementListener l );


  /**
   *  remove listener to all events in for all elements in the repository
   *
   * @param  l  listener to remove
   * @since     0.0.2
   */
  public void removeElementListener( MDFElementListener l );

}


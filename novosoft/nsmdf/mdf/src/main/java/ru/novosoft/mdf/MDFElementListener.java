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

/**
 *  listener for repository events
 *
 * @author    const
 * @since     0.0.1
 */
public interface MDFElementListener extends java.util.EventListener
{
  /**
   *  property of element have been set
   *
   * @param  e  event
   * @since     0.0.1
   */
  void propertySet( MDFElementEvent e );


  /**
   *  something have been added to property
   *
   * @param  e  event
   * @since     0.0.1
   */
  void itemAdded( MDFElementEvent e );


  /**
   *  something have been removed from property
   *
   * @param  e  event
   * @since     0.0.1
   */
  void itemRemoved( MDFElementEvent e );


  /**
   *  something have been replaced at property
   *
   * @param  e  event
   * @since     0.0.1
   */
  void itemSet( MDFElementEvent e );


  /**
   *  element have beed removed
   *
   * @param  e  element
   * @since 0.0.1
   */
  void removed( MDFElementEvent e );


  /**
   *  element have been created
   *
   * @param  e  element
   * @since 0.0.1
   */
  void created( MDFElementEvent e );
}


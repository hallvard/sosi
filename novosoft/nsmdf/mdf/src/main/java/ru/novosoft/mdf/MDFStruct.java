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
 *  Base class for structs in the model
 *
 * @author    const
 * @since     0.0.1
 */
public abstract class MDFStruct
{
  /**
   *  frozen state
   *
   * @since    0.0.1
   */
  private boolean frozen = false;


  /**
   *  freeze an object. object could not be modifed if it is frozen.
   *
   * @since    0.0.1
   */
  public final void mdfFreeze()
  {
    frozen = true;
  }


  /**
   *  check if object is frozen
   *
   * @return    true if object is frozen
   * @since     0.0.1
   */
  public final boolean mdfIsFrozen()
  {
    return frozen;
  }


  /**
   *  This method is called before any modification of the struct.
   *
   * @since    0.0.1
   */
  protected final void mdfPreModify()
  {
    if ( frozen )
    {
      throw new RuntimeException();
    }
  }
}


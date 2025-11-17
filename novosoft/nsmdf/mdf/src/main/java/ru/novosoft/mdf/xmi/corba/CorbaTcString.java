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
package ru.novosoft.mdf.xmi.corba;
/**
 *  string typecode
 *
 * @author    const
 * @since     0.0.1
 */
public final class CorbaTcString extends CorbaTypeCode
{
  /**
   *  maximum length of string
   *
   * @since    0.0.1
   */
  private final int length;


  /**
   *  Constructor for the CorbaTcString object
   *
   * @since
   */
  public CorbaTcString()
  {
    length = 0;
  }


  /**
   *  Constructor for the CorbaTcString object
   *
   * @param  l  maximum length of string
   * @since     0.0.1
   */
  public CorbaTcString( int l )
  {
    length = l;
  }


  /**
   *  Gets the Length attribute of the CorbaTcString object
   *
   * @return    The Length value
   * @since
   */
  public int getLength()
  {
    return length;
  }

}


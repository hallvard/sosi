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
 *  CorbaTypeCode base class. This class contain variables that are commonly
 *  used in derivaed classes.
 *
 * @author    const
 * @since     0.0.1
 */
public abstract class CorbaTypeCode
{
  /**
   *  name of typecode
   *
   * @since    0.0.1
   */
  private final String name;
  /**
   *  id of typecode
   *
   * @since    0.0.1
   */
  private final String id;
  /**
   *  type of typecode (used in fields and structs)
   *
   * @since    0.0.1
   */
  private final CorbaTypeCode type;


  /**
   *  Constructor for the CorbaTypeCode object
   *
   * @since    0.0.1
   */
  protected CorbaTypeCode()
  {
    id = null;
    name = null;
    type = null;
  }


  /**
   *  Constructor for the CorbaTypeCode object
   *
   * @param  nm  name
   * @param  i   id
   * @param  tc  type
   * @since      0.0.1
   */
  protected CorbaTypeCode( String nm, String i, CorbaTypeCode tc )
  {
    id = i;
    name = nm;
    type = tc;
  }


  /**
   *  Constructor for the CorbaTypeCode object
   *
   * @param  nm  name
   * @since      0.0.1
   */
  protected CorbaTypeCode( String nm )
  {
    id = null;
    name = nm;
    type = null;
  }


  /**
   *  Constructor for the CorbaTypeCode object
   *
   * @param  nm  name
   * @param  i   id
   * @since      0.0.1
   */
  protected CorbaTypeCode( String nm, String i )
  {
    id = i;
    name = nm;
    type = null;
  }


  /**
   *  Constructor for the CorbaTypeCode object
   *
   * @param  nm  name
   * @param  tc  type
   * @since
   */
  protected CorbaTypeCode( String nm, CorbaTypeCode tc )
  {
    id = null;
    name = nm;
    type = tc;
  }


  /**
   *  Gets the Name attribute of the CorbaTypeCode object
   *
   * @return    The Name value
   * @since     0.0.1
   */
  public String getName()
  {
    return name;
  }


  /**
   *  Gets the Id attribute of the CorbaTypeCode object
   *
   * @return    The Id value
   * @since
   */
  public String getId()
  {
    return id;
  }


  /**
   *  Gets the Type attribute of the CorbaTypeCode object
   *
   * @return    The Type value
   * @since     0.0.1
   */
  public CorbaTypeCode getType()
  {
    return type;
  }

}


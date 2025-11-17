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
 *  This class represent XmiAny value in the model.
 *
 * @author    const
 * @since     0.0.1
 */
public final class XmiAny
{
  /**
   *  typecode for XmiAny
   *
   * @since    0.0.1
   */
  private final CorbaTypeCode typeCode;
  /**
   *  value for XmiAny
   *
   * @since    0.0.1
   */
  private final Object value;

  /**
   *  Name of XMI.any. I do not have any idea why it is needed but there is an
   *  attribute for it.
   *
   * @since    0.0.1
   */
  private final String name;


  /**
   *  Constructor for the XmiAny object
   *
   * @param  tc   typcode of value
   * @param  val  java object that represent value according to OMG
   *      specificaion.
   * @since       0.0.1
   */
  public XmiAny( CorbaTypeCode tc, Object val )
  {
    typeCode = tc;
    value = val;
    name = "";
  }


  /**
   *  Constructor for the XmiAny object
   *
   * @param  tc   typcode of value
   * @param  val  java object that represent value according to OMG
   *      specificaion.
   * @param  nm   name
   * @since       0.0.1
   */
  public XmiAny( CorbaTypeCode tc, Object val, String nm )
  {
    typeCode = tc;
    value = val;
    name = nm;
  }


  /**
   *  Gets the TypeCode attribute of the XmiAny object
   *
   * @return    type of XMI.any
   * @since     0.0.1
   */
  public CorbaTypeCode getTypeCode()
  {
    return typeCode;
  }


  /**
   *  Gets the Value attribute of the XmiAny object
   *
   * @return    value of XMI.any
   * @since     0.0.1
   */
  public Object getValue()
  {
    return value;
  }


  /**
   *  Gets the Name attribute of the XmiAny object
   *
   * @return    The Name value
   * @since     0.0.1
   */
  public String getName()
  {
    return name;
  }

}


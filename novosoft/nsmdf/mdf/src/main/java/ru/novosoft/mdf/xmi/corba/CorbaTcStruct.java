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
import java.util.*;

/**
 *  struct typecode
 *
 * @author    const
 * @since     0.0.1
 */
public final class CorbaTcStruct extends CorbaTypeCode
{
  /**
   *  list of CorbaTcField objects
   *
   * @since    0.0.1
   */
  private final List<CorbaTcField> fields;


  /**
   *  Constructor for the CorbaTcEnum object
   *
   * @param  nm  name
   * @param  id  id
   * @param  fs  list of fields as CorbaTcField objects
   * @since      0.0.1
   */
  public CorbaTcStruct( String nm, String id, List<CorbaTcField> fs )
  {
    super( nm, id );
    fields = Collections.unmodifiableList( new ArrayList<CorbaTcField>( fs ) );
  }


  /**
   *  Gets the Fields attribute of the CorbaTcStruct object
   *
   * @return    The Fields value as list of CorbaTcField objects.
   * @since     0.0.1
   */
  public List<CorbaTcField> getFields()
  {
    return fields;
  }

}


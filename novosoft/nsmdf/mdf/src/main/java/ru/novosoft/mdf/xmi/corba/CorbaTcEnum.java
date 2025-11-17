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
 *  enumeration typecode
 *
 * @author    const
 * @since     0.0.1
 */
public final class CorbaTcEnum extends CorbaTypeCode
{
  /**
   *  list of CorbaTcEnumLabel objects
   *
   * @since    0.0.1
   */
  private final List<CorbaTcEnumLabel> labels;


  /**
   *  Constructor for the CorbaTcEnum object
   *
   * @param  nm    name
   * @param  id    id
   * @param  lits  list of literals as CorbaTcEnumLabel objects
   * @since        0.0.1
   */
  public CorbaTcEnum( String nm, String id, List<CorbaTcEnumLabel> lits )
  {
    super( nm, id );
    labels = Collections.unmodifiableList( new ArrayList<CorbaTcEnumLabel>( lits ) );
  }


  /**
   *  Gets the Literals attribute of the CorbaTcEnum object
   *
   * @return    The Literals value as list of CorbaTcEnumLabel objects.
   * @since     0.0.1
   */
  public List<CorbaTcEnumLabel> getLabels()
  {
    return labels;
  }

}


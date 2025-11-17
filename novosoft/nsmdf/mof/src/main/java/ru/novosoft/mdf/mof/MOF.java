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
package ru.novosoft.mdf.mof;

import java.util.Iterator;
import java.util.Set;
import ru.novosoft.mdf.MDFElement;
import ru.novosoft.mdf.mof.model.MAggregationKind;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MAssociationEnd;
import ru.novosoft.mdf.mof.model.MReference;
import ru.novosoft.mdf.mof.model.MRefersTo;

/**
 *  Utility class for MOF. This class assume valid mof model for efficiency.
 *  Sometimes it detects bugs in model, sometimes it misses them.
 *
 * @author    const
 * @since     0.0.2
 */
public final class MOF
{
  /**
   *  Gets association ends for associations
   *
   * @param  a  association
   * @return    association ends
   * @since     0.0.2
   */
  public static MAssociationEnd[] getAssociationEnds( MAssociation a )
  {
    MAssociationEnd rc[] = new MAssociationEnd[2];
    for ( Iterator<MDFElement> j = a.getContents().iterator(); j.hasNext();  )
    {
      MDFElement e = j.next();
      if ( e instanceof MAssociationEnd )
      {
        if ( rc[0] == null )
        {
          rc[0] = ( MAssociationEnd ) e;
          continue;
        }
        if ( rc[1] == null )
        {
          rc[1] = ( MAssociationEnd ) e;
          return rc;
        }
      }
    }
    throw new RuntimeException( "Missed association end." );
  }


  /**
   *  Gets the Opposite End for association end
   *
   * @param  ae  association end
   * @return     opposite association end
   * @since      0.0.2
   */
  public static MAssociationEnd getOppositeEnd( MAssociationEnd ae )
  {
    MAssociation a = ( MAssociation ) ae.getContainer();
    for ( Iterator i = a.getContents().iterator(); i.hasNext();  )
    {
      Object o = i.next();
      if ( o instanceof MAssociationEnd && o != ae )
      {
        return ( MAssociationEnd ) o;
      }
    }
    throw new RuntimeException( "bad model, association only with one end." );
  }


  /**
   *  Gets the Reference for association end. This methos is able to handle only
   *  one reference for association end.
   *
   * @param  oe  association end for which reference should be got
   * @return     Reference or null if end do not have an association end.
   * @since      0.0.2
   */
  public static MReference getReferent( MAssociationEnd oe )
  {
    MRefersTo a = ( MRefersTo ) oe.mdfGetRepository().getMetaObject( MRefersTo.class );
    Set c = a.getReferent( oe );
    if ( c.size() > 1 )
    {
      throw new RuntimeException( "Too many references. The program need redesign to handle this model. " + c );
    }
    if ( c.size() == 1 )
    {
      MReference r = ( MReference ) c.iterator().next();
      return r;
    }
    else
    {
      return null;
    }
  }


  /**
   *  check if association end is ordered
   *
   * @param  ae  association end
   * @return     true if ordered
   * @since      0.0.2
   */
  public static boolean isOrdered( MAssociationEnd ae )
  {
    return ae.getMultiplicity().getIsOrdered();
  }


  /**
   *  check if association end is ordered
   *
   * @param  ae  association end
   * @return     true if ordered
   * @since      0.0.2
   */
  public static boolean isComposite( MAssociationEnd ae )
  {
    return ae.getAggregation() == MAggregationKind.COMPOSITE;
  }
}


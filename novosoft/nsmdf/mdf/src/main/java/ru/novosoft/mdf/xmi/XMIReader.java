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
package ru.novosoft.mdf.xmi;

import ru.novosoft.mdf.MDFRepository;
/**
 *  Base class for XMIReader
 *
 * @author    const
 * @since     0.0.1
 */
public abstract class XMIReader
{
  /**
   *  read contents of file to mdf repository
   *
   * @param  r     repository
   * @param  file  file to read
   * @since        0.0.1
   */
  public abstract void read( ru.novosoft.mdf.MDFRepository r, String file );


  /**
   *  read input stream to mdf repository
   *
   * @param  r   repository
   * @param  is  stream to read
   * @since      0.0.1
   */
  public abstract void read( ru.novosoft.mdf.MDFRepository r, java.io.InputStream is );


  /**
   *  Test method that read xmi froms stdin and write it to stdout. As argument
   *  it takes repository class name.
   *
   * @param  args  Description of Parameter
   * @since        0.0.1
   */
  public static void main( String args[] )
  {
    try
    {
      Class<?> c = Class.forName( args[0] );
      MDFRepository r = ( MDFRepository ) c.newInstance();
      r.getXMIReader("1.1").read( r, System.in );
      r.getXMIWriter("1.1").write( r, System.out );
    }
    catch ( Exception ex )
    {
      ex.printStackTrace();
    }
  }
}

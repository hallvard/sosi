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
/**
 *  Base class for XMI writer
 *
 * @author    const
 * @since     0.0.1
 */
public abstract class XMIWriter
{
  /**
   *  Write MDF repository to file
   *
   * @param  r     repository
   * @param  file  file to write to
   * @since        0.0.1
   */
  public abstract void write( ru.novosoft.mdf.MDFRepository r, String file );


  /**
   *  Write MDF repository to output stream.
   *
   * @param  r     repository
   * @param  out   Description of Parameter
   * @since        0.0.1
   */
  public abstract void write( ru.novosoft.mdf.MDFRepository r, java.io.OutputStream out );

}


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
package ru.novosoft.mdf.generator;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *  base class for generator writers, it do not have coupling with MOF yet, but
 *  it do have coupling with java.
 *
 * @author    const
 * @author    mirt
 * @since     0.0.1
 */
public class GenMMWriter extends PrintWriter
{
  /**
   *  pointer to the generator object.
   *
   * @since    0.0.1
   */
  GenMM generator;
  /**
   *  number of iterator. this variable could be used for generating temporary
   *  variables.
   *
   * @since    0.0.1
   */
  private int iterNum = 0;
  /**
   *  current indentation level
   *
   * @since    0.0.1
   */
  private int indentLevel = 0;
  /**
   *  indetentation sting.
   *
   * @since    0.0.1
   */
  private String indentString = "  ";
  /**
   *  interface class for bags.
   *
   * @since    0.0.1
   */
  public final static String bag = "java.util.Collection";
  /**
   *  interface class for sets
   *
   * @since    0.0.1
   */
  public final static String set = "java.util.Set";
  /**
   *  interface class for lists
   *
   * @since    0.0.1
   */
  public final static String list = "java.util.List";
  /**
   *  implementation class for sets
   *
   * @since    0.0.1
   */
  public final static String iset = "java.util.HashSet";
  /**
   *  implementation class for bags
   *
   * @since    0.0.1
   */
  public final static String ibag = "java.util.ArrayList";
  /**
   *  implementation class for lists
   *
   * @since    0.0.1
   */
  public final static String ilist = "java.util.ArrayList";


  /**
   *  Constructor for the GenMMWriter object
   *
   * @param  generator        Generator for object
   * @param  pkg              package of java class
   * @param  file             file name to generate
   * @exception  IOException  exception thrown if there are problems
   * @since                   0.0.1
   */
  public GenMMWriter( GenMM generator, String pkg, String file ) throws IOException
  {
    super( new FileWriter( generator.getFileName( pkg, file ) ) );
    this.generator = generator;
  }


  /**
   *  Gets the Generator attribute of the GenMMWriter object
   *
   * @return    the generator
   * @since     0.0.1
   */
  public GenMM getGenerator()
  {
    return generator;
  }


  /**
   *  generate disclaimers and version information.
   *
   * @since    0.0.1
   */
  public void prolog()
  {
    Package p = GenMM.class.getPackage();
    sline( "// this file were generated on " + LocalDate.now()
         + " by Novosoft Metadata Framework " );
    if ( p != null )
    {
      println( "version " + p.getImplementationVersion() );
    }
    else
    {
      println();
    }
    line();
  }


  /**
   *  print empty line
   *
   * @since    0.0.1
   */
  public void line()
  {
    sline();
    println();
  }


  /**
   *  print line indented to current level.
   *
   * @param  s  line to print
   * @since     0.0.1
   */
  public void line( String s )
  {
    sline();
    println( s );
  }


  /**
   *  Start print indeneted line. Use print() to continue printig it and
   *  println() to finish printing.
   *
   * @since    0.0.1
   */
  public void sline()
  {
    for ( int i = 0; i < indentLevel; i++ )
    {
      print( indentString );
    }
  }


  /**
   *  Start print indeneted line with string. Use print() to continue printig it
   *  and println() to finish printing.
   *
   * @param  s  string to print.
   * @since     0.0.1
   */
  public void sline( String s )
  {
    sline();
    print( s );
  }


  /**
   *  increase indentation level.
   *
   * @since    0.0.1
   */
  public void indent()
  {
    indentLevel++;
  }


  /**
   *  Decrease indentation level.
   *
   * @since    0.0.1
   */
  public void unindent()
  {
    indentLevel--;
  }


  /**
   *  increase indentation level then print line with new level.
   *
   * @param  s  line to print
   * @since     0.0.1
   */
  public void iline( String s )
  {
    indent();
    line( s );
  }


  /**
   *  decrease indentation level then print line with new level.
   *
   * @param  s  line to print
   * @since     0.0.1
   */
  public void uline( String s )
  {
    unindent();
    line( s );
  }


  /**
   *  increase indentation level then print empty line with new level.
   *
   * @since    0.0.1
   */
  public void iline()
  {
    indent();
    line();
  }


  /**
   *  decrease indentation level then print empty line with new level.
   *
   * @since    0.0.1
   */
  public void uline()
  {
    unindent();
    line();
  }


  /**
   *  start java block.
   *
   * @since    0.0.1
   */
  public void sblock()
  {
    line( "{" );
    indent();
  }


  /**
   *  end java block.
   *
   * @since    0.0.1
   */
  public void eblock()
  {
    uline( "}" );
  }


  /**
   *  start for loop
   *
   * @param  arg  text printed in () of for operator
   * @since       0.0.1
   */
  public void sfor( String arg )
  {
    line( "for (" + arg + ")" );
    sblock();
  }


  /**
   *  end for loop
   *
   * @since    0.0.1
   */
  public void efor()
  {
    eblock();
  }


  /**
   *  start if operator
   *
   * @param  arg  condition
   * @since       0.0.1
   */
  public void sif( String arg )
  {
    line( "if (" + arg + ")" );
    sblock();
  }


  /**
   *  print else separator in if() {} else {} operator
   *
   * @since    0.0.1
   */
  public void pelse()
  {
    eblock();
    line( "else" );
    sblock();
  }


  /**
   *  end if operator
   *
   * @since    0.0.1
   */
  public void eif()
  {
    eblock();
  }


  /**
   *  strat while
   *
   * @param  arg  condition
   * @since       0.0.1
   */
  public void swhile( String arg )
  {
    line( "while (" + arg + ")" );
    sblock();
  }


  /**
   *  end while
   *
   * @since    0.0.1
   */
  public void ewhile()
  {
    eblock();
  }


  /**
   *  start do
   *
   * @since    0.0.1
   */
  public void sdo()
  {
    line( "do" );
    sblock();
  }


  /**
   *  end do
   *
   * @param  arg  condition
   * @since       0.0.1
   */
  public void edo( String arg )
  {
    eblock();
    line( "while (" + arg + ")" );
  }


  /**
   *  start foreach
   *
   * @param  col   collection to iterate
   * @param  type  type of element of collection
   * @param  obj   variable that is used for to keep current value
   * @since        0.0.1
   */
  public void sforeach( String col, String type, String obj )
  {
    iterNum++;
    String ivar = "iter" + iterNum;
    line( "Iterator " + ivar + " = " + col + ".iterator();" );
    swhile( ivar + ".hasNext()" );
    line( type + " " + obj + " = (" + type + ")" + ivar + ".next();" );
  }


  /**
   *  end foreach loop
   *
   * @since 0.0.1
   */
  public void eforeach()
  {
    ewhile();
  }


  /**
   *  create variable name (adds "_")
   *
   * @param  name  name to process
   * @return       return variable name
   * @since 0.0.1
   */
  public String vname( String name )
  {
    return "_" + name;
  }


  /**
   *  custom code generator
   *
   * @since    0.0.1
   */
  public void generateCustomCode()
  {
    // insert getting custom code here
  }


  /**
   *  get indentifier in MOF indentifier 1 format. All words are in upercased
   *  format. {WOrd1 word2 Word3} =>WOrd1Word2Word3.
   *
   * @param  s  input indentifer
   * @return    value in id1 format
   * @since     0.0.1
   */
  public static String getId1( String s )
  {
    List<String> ws = parseId( s );
    StringBuffer rc = new StringBuffer();
    for ( Iterator<String> i = ws.iterator(); i.hasNext();  )
    {
      String w = ( String ) i.next();
      rc.append( Character.toUpperCase( w.charAt( 0 ) ) );
      rc.append( w.substring( 1 ) );
    }
    return rc.toString();
  }


  /**
   *  get indentifier in MOF indentifier 2 format. All words are in upercased
   *  format. {WOrd1 word2 Word3} =>word1_word2_word3.
   *
   * @param  s  input indentifer
   * @return    value in id2 format
   * @since     0.0.1
   */
  public static String getId2( String s )
  {
    List<String> ws = parseId( s );
    StringBuffer rc = new StringBuffer();
    boolean first = true;
    for ( String w : ws )
    {
      if ( first )
      {
        first = false;
      }
      else
      {
        rc.append( '_' );
      }
      rc.append( w.toLowerCase() );
    }
    return rc.toString();
  }


  /**
   *  get indentifier in MOF indentifier 3 format. All words are in upercased
   *  format. {WOrd1 word2 Word3} =>WORD1_WORD2_WORD3.
   *
   * @param  s  input indentifer
   * @return    value in id3 format
   * @since     0.0.1
   */
  public static String getId3( String s )
  {
    List<String> ws = parseId( s );
    StringBuffer rc = new StringBuffer();
    boolean first = true;
    for ( String w : ws )
    {
      if ( first )
      {
        first = false;
      }
      else
      {
        rc.append( '_' );
      }
      rc.append( w.toUpperCase() );
    }
    return rc.toString();
  }


  /**
   *  make first letter of string uppercased
   *
   * @param  a  string to process
   * @return    processed string
   * @since     0.0.1
   */
  protected static String uname( String a )
  {

    if ( a.length() > 0 )
    {
      return a.substring( 0, 1 ).toUpperCase() + a.substring( 1 );
    }
    else
    {
      return a;
    }
  }


  /**
   *  chick if character is letter
   *
   * @param  c  character to test
   * @return    true if character is letter
   * @since     0.0.1
   */
  private static boolean isLetter( char c )
  {
    return isULetter( c ) || isLLetter( c );
  }


  /**
   *  chick if character is lower case letter
   *
   * @param  c  character to test
   * @return    true if character is lower case letter
   * @since     0.0.1
   */
  private static boolean isLLetter( char c )
  {
    return c >= 'a' && c <= 'z';
  }


  /**
   *  chick if character is upper case letter
   *
   * @param  c  character to test
   * @return    true if character is upper case letter
   * @since     0.0.1
   */
  private static boolean isULetter( char c )
  {
    return c >= 'A' && c <= 'Z';
  }


  /**
   *  chick if character is digit
   *
   * @param  c  character to test
   * @return    true if character is digit
   * @since     0.0.1
   */
  private static boolean isDigit( char c )
  {
    return c >= '0' && c <= '9';
  }


  /**
   *  this method parse name to list of words
   *
   * @param  s  name
   * @return    list of words (as java.lang.String)
   * @since     0.0.1
   */
  private static List<String> parseId( String s )
  {
    List<String> rc = new ArrayList<>();
    final int LC = 0;
    // lower case letter
    final int UC = 1;
    // lower case letter
    final int NW = 2;
    // non word indentifier
    int state = NW;
    // state of last character
    final int n = s.length();
    int start = -1;
    int end = -1;
    for ( int i = 0; i < n; i++ )
    {
      final char c = s.charAt( i );
      switch ( state )
      {
        case NW:
          if ( isULetter( c ) )
          {
            start = i;
            state = UC;
          }
          else if ( isLLetter( c ) )
          {
            start = i;
            state = LC;
          }
          break;
        case LC:
          if ( isDigit( c ) || isLLetter( c ) )
          {
            // do nothing
          }
          else
          {
            rc.add( s.substring( start, i ) );
            if ( isULetter( c ) )
            {
              start = i;
              state = UC;
            }
            else
            {
              start = -1;
              state = NW;
            }
          }
          break;
        case UC:
          if ( isDigit( c ) || isULetter( c ) )
          {
            // do nothing
          }
          else if ( isLLetter( c ) )
          {
            state = LC;
          }
          else
          {
            rc.add( s.substring( start, i ) );
            start = -1;
            state = NW;
          }
          break;
      }
    }
    if ( start != -1 )
    {
      rc.add( s.substring( start ) );
    }
    //System.out.println( s + " -- " + rc );
    return rc;
  }

}



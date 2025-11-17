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

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.mof.model.MAssociation;
import ru.novosoft.mdf.mof.model.MClass;
import ru.novosoft.mdf.mof.model.MDataType;
import ru.novosoft.mdf.mof.model.MModelElement;
import ru.novosoft.mdf.mof.model.MPackage;
import ru.novosoft.mdf.xmi.corba.CorbaTcEnum;
import ru.novosoft.mdf.xmi.corba.CorbaTcStruct;
import ru.novosoft.mdf.xmi.corba.CorbaTypeCode;

/**
 *  MDF Repository Generator
 *
 * @author    const
 * @author    kamensky
 * @author    mirt
 * @author    dida
 * @since     0.0.1
 */

public class GenMM
{
  /**
   *  name of model file, it is specified in the constructor and never change.
   *
   * @since    0.0.1
   */
  final String modelFile;
  /**
   *  output directory for the generator
   *
   * @since    0.0.1
   */
  final String outputDirectory;
  /**
   *  pointer to repository containing metamodel
   *
   * @since    0.0.1
   */
  MDFRepository repository;
  /**
   *  properties of the generator
   *
   * @since    0.0.1
   */
  final Properties config = new Properties();
  /**
   *  true if interfaces need to be generated
   *
   * @since    0.0.1
   */
  final boolean generateInterfaces;
  /**
   *  true if impl classed need to be generated
   *
   * @since    0.0.1
   */
  final boolean generateImpl;
  /**
   *  map form helper intefaces to whether it is needed to create them
   *
   * @since    0.0.1
   */
  final HashMap<MClass, Boolean> implNeedHelper = new HashMap<>();
  /**
   *  set of all classes
   *
   * @since    0.0.1
   */
  HashSet<MClass> allClasses = new HashSet<>();
  /**
   *  set of all data types
   *
   * @since    0.0.1
   */
  HashSet<MDataType> allDataTypes = new HashSet<>();
  /**
   *  set of all packages
   *
   * @since    0.0.1
   */
  HashSet<MPackage> allPackages = new HashSet<>();
  /**
   *  set of all associations
   *
   * @since    0.0.1
   */
  HashSet<MAssociation> allAssociations = new HashSet<>();

  /**
   *  Map from object to name, used by genName() method
   *
   * @since    0.0.1
   */
  private HashMap<Object, String> obj2name = new HashMap<>();
  /**
   *  counter that is used by genName() method
   *
   * @since    0.0.1
   */
  private long gen_name_count = 100;
  /**
   *  This map contains as keys classes that potentially need helper interface.
   *  value is equal to Boolean.TRUE if helper interface will not be empty and
   *  Boolean.FALSE if helper interface will be empty.
   *
   * @since    0.0.1
   */
  public final static String MOF_REPOSITORY_CLASS
       = "ru.novosoft.mdf.mof.impl.MOFRepositoryImpl";


  /**
   *  Constructor for the GenMM object
   *
   * @param  mf  name of model file
   * @param  d   output directory for the generator
   * @param  cf  name of configuration file
   * @since      0.0.1
   */
  public GenMM( String mf, String d, String cf )
  {
    modelFile = mf;
    outputDirectory = d;
    loadConfig( cf );
    generateInterfaces = "true".equals( config.getProperty( "interfaces.generate" ) );
    generateImpl = "true".equals( config.getProperty( "impl.generate" ) );
    loadModel();
    collectInformation();
    generate();
  }


  /**
   *  get all classes in the source repository
   *
   * @return    all classes in the repository
   * @since     0.0.1
   */
  public Set<MClass> getAllClasses()
  {
    return allClasses;
  }


  /**
   *  get all datatypes in the repository
   *
   * @return    all data types in the repository
   * @since     0.0.1
   */
  public Set<MDataType> getAllDataTypes()
  {
    return allDataTypes;
  }


  /**
   *  get all associations in the source repository
   *
   * @return    all associations in the repository
   * @since     0.0.1
   */
  public Set<MAssociation> getAllAssociations()
  {
    return allAssociations;
  }


  /**
   *  construct full file name by output directory of generator, package and
   *  name of file. The method also creates directories to that path.
   *
   * @param  pkg   name of the package in java form
   * @param  file  name of file
   * @return       full path to file
   * @since        0.0.1
   */
  public File getFileName( String pkg, String file )
  {
    StringTokenizer stk = new StringTokenizer( pkg, ".", false );
    File rc = new File( outputDirectory );
    while ( stk.hasMoreTokens() )
    {
      String tk = stk.nextToken();
      rc = new File( rc, tk );
    }
    rc.mkdirs();
    return new File( rc, file );
  }


  /**
   *  Gets the property of the generator
   *
   * @param  k  property key
   * @return    The Property value
   * @since     0.0.1
   */
  public String getProperty( String k )
  {
    return config.getProperty( k );
  }


  /**
   *  generate all objects in model
   *
   * @since    0.0.1
   */
  public void generate()
  {
    try
    {
      for ( Iterator<MClass> i = allClasses.iterator(); i.hasNext();  )
      {
        MClass c = i.next();
        System.out.println( "generating class: " + c.getName() );
        if ( generateInterfaces )
        {
          new GenMMClass( this, c );
        }
        if ( generateImpl )
        {
          if ( needGenerateHelper( c ) )
          {
            new GenMMImplHelper( this, c );
          }
          new GenMMImplClass( this, c );
        }
      }
      for ( Iterator<MDataType> i = allDataTypes.iterator(); i.hasNext();  )
      {
        MDataType dt = i.next();
        CorbaTypeCode ctc = ( CorbaTypeCode ) dt.getTypeCode();
        //System.out.println("finding : "+((MDataType)e).getName()+" "+ctc);
        if ( ctc != null )
        {
          if ( ctc instanceof CorbaTcEnum )
          {
            if ( generateInterfaces )
            {
              System.out.println( "generating enum: " + dt.getName() );
              new GenMMEnum( this, dt );
            }
          }
          else if ( ctc instanceof CorbaTcStruct )
          {
            if ( generateInterfaces )
            {
              System.out.println( "generating struct: " + dt.getName() );
              new GenMMStruct( this, dt );
            }
          }
        }
      }
      for ( Iterator<MAssociation> i = allAssociations.iterator(); i.hasNext();  )
      {
        MAssociation a = i.next();
        // do not generate derived associations
        if ( !a.getIsDerived() )
        {
          System.out.println( "generating association: " + a.getName() );
          if ( generateInterfaces )
          {
            new GenMMAssociation( this, a );
          }
          if ( generateImpl )
          {
            new GenMMImplAssociation( this, a );
          }
        }
      }
      if ( generateImpl )
      {
        System.out.println( "generating repository...");
        new GenMMImplRepository( this, repository );
        System.out.println( "generating XMIWriter...");
        new GenMMImplXMIWriter( this, repository );
        System.out.println( "generating XMIReader...");
        new GenMMImplXMIReader( this, repository );
      }
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );// fail ant
    }
  }


  /**
   *  genearate unique name for model element
   *
   * @param  e  element for which name is generated
   * @return    unique name for element
   * @since     0.0.1
   */
  public String genName( MModelElement e )
  {
    String rc = ( String ) obj2name.get( e );
    if ( rc == null )
    {
      rc = e.getName() + gen_name_count;
      gen_name_count++;
      obj2name.put( e, rc );
    }
    return rc;
  }


  /**
   *  check if helper for supplied class need to be generated.
   *
   * @param  e  class to check
   * @return    true if helper need to be generated
   * @since     0.0.1
   */
  public boolean needGenerateHelper( MClass e )
  {
    return Boolean.TRUE.equals( implNeedHelper.get( e ) );
  }


  /**
   *  collect information about model before proceeding to the code generation.
   *  It issues calls only for important objects like packages, classes,
   *  datatypes and associations.
   *
   * @since    0.0.1
   */
  void collectInformation()
  {
    for ( Iterator i = repository.getRoots().iterator(); i.hasNext();  )
    {
      MPackage p = ( MPackage ) i.next();
      collectInformation( p );
      allPackages.add( p );
    }
  }


  /**
   *  reqursively walk in the packages and collect information about elements
   *
   * @param  p  package
   * @since     0.0.1
   */
  private void collectInformation( MPackage p )
  {
    try
    {
      Iterator<MModelElement> i = p.getContents().iterator();
      while ( i.hasNext() )
      {
        MModelElement e = i.next();
        if ( e instanceof MDataType d )
        {
          collectDataTypeInfo( d );
          allDataTypes.add( d );
        }
        else if ( e instanceof MClass cl )
        {
          collectClassInfo( cl );
          allClasses.add( cl );
        }
        else if ( e instanceof MAssociation a )
        {
          collectAssociationInfo( a );
          allAssociations.add( a );
        }
        else if ( e instanceof MPackage pack )
        {
          collectPackageInfo( pack );
          collectInformation( pack );
          allPackages.add( pack );
        }
      }
    }
    catch ( Exception ex )
    {
      System.out.println( "2 " + p.getName() );
      ex.printStackTrace( System.out );
    }
  }


  /**
   *  collects information about data type
   *
   * @param  e  data type
   * @since     0.0.1
   */
  private void collectDataTypeInfo( MDataType e )
  {
    // do nothing for now
  }


  /**
   *  collects information about class
   *
   * @param  c  class to process
   * @since     0.0.1
   */
  private void collectClassInfo( MClass c )
  {
    if ( generateImpl )
    {
      // helper interface check
      List<MClass> scs = c.getSupertypes();
      if ( scs.size() > 1 )
      {
        HashSet s = new HashSet();
        HashSet s2 = new HashSet();
        Iterator i = scs.iterator();
        MClass sc1 = ( MClass ) i.next();
        getAllSupertypes( sc1, s );
        while ( i.hasNext() )
        {
          MClass sc = ( MClass ) i.next();
          s2.add( sc );
          getAllSupertypes( sc, s2 );
        }
        s2.removeAll( s );
        s2.removeAll( implNeedHelper.keySet() );
        for ( Iterator j = s2.iterator(); j.hasNext();  )
        {
          MClass sc = ( MClass ) j.next();
          System.out.println( "-- helper: " + sc.getName() );
          implNeedHelper.put( sc, GenMMImplHelper.checkEmptyHelper( this, sc ) );
        }
      }
    }
  }


  /**
   *  collect information about association
   *
   * @param  e  association to process
   * @since     0.0.1
   */
  private void collectAssociationInfo( MAssociation e )
  {
    // do nothing for now
  }


  /**
   *  collect information about the package.
   *
   * @param  e  package to process
   * @since     0.0.1
   */
  private void collectPackageInfo( MPackage e )
  {
    // do nothing for now
  }


  /**
   *  load configuration file for model
   *
   * @param  cf  name of configuration file
   * @since      0.0.1
   */
  private void loadConfig( String cf )
  {
    try
    {
      FileInputStream in = new FileInputStream( cf );
      config.load( in );
      in.close();
    }
    catch ( RuntimeException ex )
    {
      throw ex;
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );
    }

  }


  /**
   *  Load model. If this method will complete successfull repository field will
   *  be initialized with loaded mof model. This method could throw an runtime
   *  exception. This will mean that method has not completed successfully.
   *
   * @since    0.0.1
   */
  private void loadModel()
  {
    try
    {
      Class<?> cls = Class.forName( MOF_REPOSITORY_CLASS );
      repository = ( MDFRepository ) cls.newInstance();
      //new MOFXMIReader( repository, modelFile ); // backup XMI reader
      repository.getXMIReader("1.1").read(repository, modelFile);
    }
    catch ( RuntimeException ex )
    {
      throw ex;
    }
    catch ( Exception ex )
    {
      ex.printStackTrace( System.out );
      throw new RuntimeException( ex.toString() );
    }
  }


  /**
   *  Gets all supertypes of the class
   *
   * @param  c  class to process
   * @param  s  set where to put all classes
   * @since     0.0.1
   */
  public static void getAllSupertypes( MClass c, Set s )
  {
    for ( Iterator i = c.getSupertypes().iterator(); i.hasNext();  )
    {
      MClass sc = ( MClass ) i.next();
      s.add( sc );
      getAllSupertypes( sc, s );
    }
  }


  /**
   *  entry point for generator
   *
   * @param  args  arguments passed to it
   * @since        0.0.1
   */
  public static void main( String args[] )
  {
    try
    {
      String mf = null;// name of model file
      String d = null;// output directory
      String cf = null;// name of config file
      final int n = args.length;
      for ( int i = 0; i < n; i++ )
      {
        if ( "-model".equals( args[i] ) )
        {
          if ( mf != null || i + 1 >= n )
          {
            usage();
          }
          mf = args[i + 1];
          i++;
        }
        if ( "-d".equals( args[i] ) )
        {
          if ( d != null || i + 1 >= n )
          {
            usage();
          }
          d = args[i + 1];
          i++;
        }
        if ( "-config".equals( args[i] ) )
        {
          if ( cf != null || i + 1 >= n )
          {
            usage();
          }
          cf = args[i + 1];
          i++;
        }
      }
      new GenMM( mf, d, cf );
    }
    catch ( RuntimeException ex )
    {
      ex.printStackTrace( System.out );
      throw ex;
    }
  }


  /**
   *  print usage for program and throw an exception.
   *
   * @since    0.0.1
   */
  public static void usage()
  {
    // print usage
    System.out.println( "GenMM: Novosoft Metadata Framework generator" );
    System.out.println( "usage:" );
    System.out.println( "GenMM -model <model file> -d <output directory> " +
        "-config <config file>" );
    System.out.println( " <model file> - file that contain metamodel " +
        "which will be used for generation" );
    System.out.println( " <output directory> - directory where files will be put" );
    System.out.println( " <config file> - configuration file that tailor" +
        "generation process" );
    // throw runtime excpetion in order to make ant goal fail
    throw new RuntimeException( "command line is incorrect" );
  }
}

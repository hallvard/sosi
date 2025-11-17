/* Novosoft Metadata Framework for Java. 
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

package ru.novosoft.mdf.undo;

import java.util.ArrayList;
import java.util.TooManyListenersException;
import ru.novosoft.mdf.MDFRepository;
import ru.novosoft.mdf.impl.MDFRepositoryImpl;

/** This is a sample undo mamanager that implement checkpoint undo ideology.
  */

public class MDFCheckPointUndoManager
{
  private MDFRepository repository;
  
  protected MDFCheckPointUndoManager(MDFRepository rep) 
  {
    repository = rep;
  }
  
  static class UndoManagerProxy implements MDFUndoManager
  {
    public void enlistUndo(MDFUndoableAction a)
    {
      if(undo_policy == UNDO_POLICY_ENABLED)
        enlistUndo(a);
    }
  }
  static final UndoManagerProxy proxy = new UndoManagerProxy();


  public static final int UNDO_POLICY_DISABLED = 0;
  public static final int UNDO_POLICY_ENABLED = 1;
  private static final int UNDO_POLICY_UNDOING = 2;
  private static final int UNDO_POLICY_REDOING = 3;
  static int undo_policy = UNDO_POLICY_DISABLED;
  public void setUndoPolicy(int policy)
  { 
    if (undo_policy == UNDO_POLICY_DISABLED && policy == UNDO_POLICY_ENABLED)
    {
      try
      {
        ((MDFRepositoryImpl)repository).addUndoManager(proxy);
      }
      catch(TooManyListenersException ex)
      {
        throw new IllegalStateException("undo manager is already registered with factory");
      }
    }
    if (undo_policy == UNDO_POLICY_ENABLED && policy == UNDO_POLICY_DISABLED)
    {
      forget(getCheckPoint());
      ((MDFRepositoryImpl)repository).removeUndoManager(proxy);
    }
    undo_policy = policy;
  }
  public int getUndoPolicy()
  { 
    return undo_policy;
  }

  static int currentCheckPointPosition;
  static boolean addingUndo; 
  static ArrayList<Object> undoStack = new ArrayList<>(1024);
  static
  {
    currentCheckPointPosition = 0;
    addingUndo = false;
    undoStack.add(new MDFCheckPoint(0));
  }

  /** get check point */
  public MDFCheckPoint getCheckPoint()
  {
    addingUndo = false;
    if (undo_policy == UNDO_POLICY_DISABLED)
    {
      throw new IllegalStateException("undo support is disabled.");
    }
    
    MDFCheckPoint rc;
    if (currentCheckPointPosition == undoStack.size()-1)
    {
      rc = (MDFCheckPoint)undoStack.get(currentCheckPointPosition);
      //System.out.println("test got: "+currentCheckPointPosition);
    }
    else
    {
      currentCheckPointPosition = undoStack.size();
      rc = new MDFCheckPoint(currentCheckPointPosition);
      undoStack.add(rc);
      //System.out.println("test added: "+currentCheckPointPosition);
    }
    return rc;
  }

  /** undo changes so state is the same as were when the check point was got */
  public void undo(MDFCheckPoint c)
  {
    if (undo_policy == UNDO_POLICY_DISABLED)
    {
      throw new IllegalStateException("undo support is disabled.");
    }
    addingUndo = false;
    setUndoPolicy(UNDO_POLICY_UNDOING);
    if (!c.canBeUndone())
    {
      throw new IllegalArgumentException();
    }
    for (int i = currentCheckPointPosition; i > c.stackPosition; i--)
    {
      Object o = undoStack.get(i);
      if (o instanceof MDFUndoableAction u)
      {
        u.undo();
        //System.out.println("undoing "+i+" "+u);
      }
    }
    currentCheckPointPosition = c.stackPosition;
    setUndoPolicy(UNDO_POLICY_ENABLED);
  }

  /** undo changes so state is the same as were when the check point was got */
  public void redo(MDFCheckPoint c)
  {
    addingUndo = false;
    if (undo_policy == UNDO_POLICY_DISABLED)
    {
      throw new IllegalStateException("undo support is disabled.");
    }
    setUndoPolicy(UNDO_POLICY_REDOING);
    if (!c.canBeRedone())
    {
      throw new IllegalArgumentException();
    }
    for (int i = currentCheckPointPosition+1; i < c.stackPosition; i++)
    {
      Object o = undoStack.get(i);
      if (o instanceof MDFUndoableAction u)
      {
        u.redo();
        //System.out.println("redoing "+i+" "+u);
      }
    }
    currentCheckPointPosition = c.stackPosition;
    setUndoPolicy(UNDO_POLICY_ENABLED);
  }

  /** forget information about all changes done before this checkpoint */
  public void forget(MDFCheckPoint c)
  {
    if (undo_policy == UNDO_POLICY_DISABLED)
    {
      throw new IllegalStateException("undo support is disabled.");
    }
    for (int i = currentCheckPointPosition-1; i >= 0; i--)
    {
      Object o = undoStack.get(i);
      if (o instanceof MDFCheckPoint ic)
      {
        ic.valid = false;
      }
    }
    for (int i = currentCheckPointPosition-1; i >= 0; i--)
    {
      undoStack.remove(0);
    }
    currentCheckPointPosition = c.stackPosition;
  }
  

  void enlistUndo(MDFUndoableAction u)
  {
    // clear redo stack
    if (!addingUndo && currentCheckPointPosition < undoStack.size()-1)
    {
      while (currentCheckPointPosition != undoStack.size()-1)
      {
        undoStack.remove(currentCheckPointPosition+1);
      }
    }
    undoStack.add(u);
    addingUndo = true;
  }

}

import java.net.*;
import java.io.*;

public class SharedActionState{
	
	private SharedActionState mySharedObj;
	private String myThreadName;
	private double mySharedVariable;
	private int apples;
	private int oranges;
	private boolean accessing=false; // true a thread has a lock, false otherwise
	private int threadsWaiting=0; // number of waiting writers

// Constructor	
	
	SharedActionState(int startApples, int startOranges) {
		apples= startApples;
		oranges = startOranges;
	}

//Attempt to aquire a lock
	
	  public synchronized void acquireLock() throws InterruptedException{
	        Thread me = Thread.currentThread(); // get a ref to the current thread
	        System.out.println(me.getName()+" is attempting to acquire a lock!");	
	        ++threadsWaiting;
		    while (accessing) {  // while someone else is accessing or threadsWaiting > 0
		      System.out.println(me.getName()+" waiting to get a lock as someone else is accessing...");
		      //wait for the lock to be released - see releaseLock() below
		      wait();
		    }
		    // nobody has got a lock so get one
		    --threadsWaiting;
		    accessing = true;
		    System.out.println(me.getName()+" got a lock!"); 
		  }

		  // Releases a lock to when a thread is finished
		  
		  public synchronized void releaseLock() {
			  //release the lock and tell everyone
		      accessing = false;
		      notifyAll();
		      Thread me = Thread.currentThread(); // get a ref to the current thread
		      System.out.println(me.getName()+" released a lock!");
		  }
	
	
    /* The processInput method */

	public synchronized String processInput(String myThreadName, String theInput) {
    		System.out.println(myThreadName + " received "+ theInput);
    		String theOutput = null;
    		int num = 0;
    		
    	   if (theInput.contains("(") && theInput.contains(")")) {
    	        try {
    	            num = Integer.parseInt(
    	                theInput.substring(theInput.indexOf("(") + 1, theInput.indexOf(")"))
    	            );
    	        } catch (NumberFormatException e) {
    	            return "Invalid number format";
    	        }
    	    }	
    	//BUY ORANGES COMMAND//
    		if (theInput.toLowerCase().startsWith("buy_oranges(")) {
    			
    			if (myThreadName.equals("CustomerA") || myThreadName.equals("CustomerB") ) {
    				
    				if(num > oranges) {
    					theOutput = "Not enough oranges in stock. Available: "+ oranges;
    				}
    				if (num < 0) {
    				    theOutput = "Quantity cannot be negative.";
    				}
    				else {
    				oranges -= num;
    				
    				System.out.println(myThreadName + " bought an orange");
    				theOutput = "Success!You have bought" + num + " oranges.";
    			}
    				}
    	
    		}
    	//BUY APPLES COMMAND//
    		
    	 else if (theInput.toLowerCase().startsWith("buy_apples(")) {
    		
    			if (myThreadName.equals("CustomerA") || myThreadName.equals("CustomerB") ) {
    				if(num > apples || num < 0) {
    					theOutput = "Not enough apples in stock. Available: "+ apples;
    				}
    				if (num < 0) {
    				    theOutput = "Quantity cannot be negative.";
    				}
    				else {
    				apples-= num;
    				
   				System.out.println(myThreadName + " bought an apple");
   				theOutput = " Success! You have bought " + num + " apples.";
    			}

    		}
    	 }
    	// ADD ORANGES COMMAND//
    	 else if (theInput.toLowerCase().startsWith("add_oranges(")) {
    		
    			if (myThreadName.equals("Supplier")) {
    				
    				if (num < 0) {
    				    theOutput = "Quantity cannot be negative.";
    				}
    				else{ 
    					oranges += num;
    				
    				
    				System.out.println(myThreadName + " added an orange");
    				theOutput = " Success! You have added " + num + " oranges.";
    			}
    				}
    		}
    		
        	// ADD APPLES COMMAND//
    	 else if (theInput.toLowerCase().startsWith("add_apples(")) {
    		
    			if (myThreadName.equals("Supplier")) {
    				
    				if (num < 0) {
    				    theOutput = "Quantity cannot be negative.";
    				} 
    				else {
    					apples += num;
    				
    				
    				System.out.println(myThreadName + " added an apple");
    				theOutput = " Success!You have added " + num + " apples.";
    			}
    				}

    			
    		}
    		// CHECK STOCK
    	 else if (theInput.equalsIgnoreCase("Check_stock")) {
    			if (myThreadName.equals("CustomerA") || myThreadName.equals("CustomerB")|| myThreadName.equals("Supplier")) {
    				System.out.println(myThreadName + " checked the stock.");
    				theOutput = "Current Stock is Apples: " + apples + ", Oranges: " + oranges;
    			}	
    			
    	
    		}
    		
    		//incorrect request/ incorrect format
    		
    		else { 
    			 if (myThreadName.equals("Supplier") && theInput.toLowerCase().startsWith("buy_")) {
					
    				theOutput = " Supplier cannot buy items ";
    			}
    			 else if ((myThreadName.equals("CustomerA") || myThreadName.equals("CustomerB"))
    					 && theInput.toLowerCase().startsWith("add_"))  {
 					
     				theOutput = " Customers cannot add items ";
     			}
    		    else {
    		    	theOutput = " Incorrect request received";
    		    }
    		}
 
     		//Return the output message to the ActionServer
    		System.out.println(theOutput);
    		return theOutput;
    		}
    		
	}



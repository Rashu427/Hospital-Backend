package com.nexdew.sum.healthcare.exception;


public class EntityAlreadyExistsException extends RuntimeException {
	
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public EntityAlreadyExistsException(String s)
    {
        super(s);
    }

    public static class CommonMessageExecption extends RuntimeException {

        /**
         *
         */
        private static final long serialVersionUID = 1L;

        public CommonMessageExecption(String message) {
            super(message);
        }
    }
}
package com.example.SpringAI.Exception;


public class InvalidAnswerException extends RuntimeException {

    public InvalidAnswerException(String question, String answer){
        super(
                "Answer check failed :" + answer + "\" " +
                "is not correct for the question \"" + question + "\"."
        );
    }

}

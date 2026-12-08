package fr.can7.outil.exceptions;

public class FormeBddError extends Error {

        public FormeBddError(String message) {
                super(message);
        }

        public FormeBddError(String message, Throwable cause) {
                super(message, cause);
        }

}
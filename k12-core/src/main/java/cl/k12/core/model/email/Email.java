package cl.k12.core.model.email;

import java.util.List;

public class Email {

    private String subject;

    private String body;

    private List<EmailAddress> to;

    private List<EmailAddress> cc;

    private List<EmailAddress> bcc;

    public Email () {
    }

    public static void send (String subject, String to, String body) {
    }

    public List<EmailAddress> getBcc () {
        return bcc;
    }

    public void setBcc (List<EmailAddress> val) {
        this.bcc = val;
    }

    public String getBody () {
        return body;
    }

    public void setBody (String val) {
        this.body = val;
    }

    public List<EmailAddress> getCc () {
        return cc;
    }

    public void setCc (List<EmailAddress> val) {
        this.cc = val;
    }

    public String getSubject () {
        return subject;
    }

    public void setSubject (String val) {
        this.subject = val;
    }

    public List<EmailAddress> getTo () {
        return to;
    }

    public void setTo (List<EmailAddress> val) {
        this.to = val;
    }

    public void send () {
    }

}


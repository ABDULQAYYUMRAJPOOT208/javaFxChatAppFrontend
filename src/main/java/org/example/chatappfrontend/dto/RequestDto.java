package org.example.chatappfrontend.dto;

public class RequestDto {
    private int id;
    private String username;
    private String email;
    private boolean incoming;

    public int getId() {
        return id;
    }
    public RequestDto(){}
    public RequestDto(int id, String username, String email, boolean incoming) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.incoming = incoming;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "RequestDto{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", incoming=" + incoming +
                '}';
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isIncoming() {
        return incoming;
    }

    public void setIncoming(boolean incoming) {
        this.incoming = incoming;
    }
}

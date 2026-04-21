package com.sampatil.myachievementapp.models;

public class Achievement {
    private String id;
    private String student_id;
    private String teacher_id;
    private String title;
    private String category;
    private String description;
    private String date;
    private String file_url;
    private String status;
    private String remark;
    private String created_at;

    public Achievement(String student_id, String teacher_id, String title, String category, 
                       String description, String date, String file_url, String status) {
        this.student_id = student_id;
        this.teacher_id = teacher_id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.date = date;
        this.file_url = file_url;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return student_id; }
    public void setStudentId(String student_id) { this.student_id = student_id; }
    public String getTeacherId() { return teacher_id; }
    public void setTeacherId(String teacher_id) { this.teacher_id = teacher_id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getFileUrl() { return file_url; }
    public void setFileUrl(String file_url) { this.file_url = file_url; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getCreatedAt() { return created_at; }
    public void setCreatedAt(String created_at) { this.created_at = created_at; }
}

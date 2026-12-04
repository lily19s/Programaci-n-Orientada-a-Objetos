package com.example._models;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import com.example._core.RecordUtil;
import com.example._enums.Priority;
import com.example._enums.Status;

public class DashboardTask extends Entity implements Schedulable {

    private String title;
    private String description;
    private Date date;
    private int userID;
    private int categoryID;
    private Priority priority;
    private Status status;
    private TeamMember assignee;
    private Category category;

    // constructor
    public DashboardTask(String title, String description, Date date, int userID, int categoryID, Priority priority,
            Status status) {
        this.categoryID = categoryID;
        this.date = date;
        this.description = description;
        this.priority = priority;
        this.title = title;
        this.userID = userID;
        this.status = status;
    }

    public DashboardTask(String title, String description, Date date, Priority priority) {
        this(title, description, date, 0, 0, priority, Status.TODO);
    }

    // getters and setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public TeamMember getAssignee() {
        return assignee;
    }

    public void setAssignee(TeamMember assignee) {
        this.assignee = assignee;
        this.userID = (assignee == null) ? 0 : assignee.getId();
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
        this.categoryID = (category == null) ? 0 : category.getId();
    }

    @Override
    public LocalDate getDueDate() {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public String toRecord() {
        return RecordUtil.join(
                getId(),
                title,
                description,
                priority.name(),
                getDueDate(),
                status.name(),
                category == null ? 0 : category.getId(),
                assignee == null ? 0 : assignee.getId());
    }

    public static DashboardTask fromRecord(String[] f, List<Category> categories, List<TeamMember> members) {
        Date date = Date.from(LocalDate.parse(f[4]).atStartOfDay(ZoneId.systemDefault()).toInstant());

        DashboardTask task = new DashboardTask(f[1], f[2], date, 0, 0,
                Priority.valueOf(f[3]), Status.valueOf(f[5]));
        task.setId(Integer.parseInt(f[0]));

        int categoryId = Integer.parseInt(f[6]);
        for (Category category : categories) {
            if (category.getId() == categoryId) {
                task.setCategory(category);
            }
        }

        int memberId = Integer.parseInt(f[7]);
        for (TeamMember member : members) {
            if (member.getId() == memberId) {
                task.setAssignee(member);
            }
        }
        return task;
    }

    @Override
    public String toString() {
        String text = ""
                + "title='" + getTitle() + "\n"
                + ", description='" + getDescription() + "\n"
                + ", date=" + getDate() + "\n"
                + ", userID=" + getUserID() + "\n"
                + ", categoryID=" + getCategoryID() + "\n"
                + ", priority=" + getPriority() + "\n";
        return text;
    }

}
package com.example.funding.application.applicant;

public class ProjectMembershipRequiredException extends IllegalStateException {
    public ProjectMembershipRequiredException() {
        super("当前用户未加入该项目");
    }
}

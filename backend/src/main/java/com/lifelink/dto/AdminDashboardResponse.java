
package com.lifelink.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminDashboardResponse {

    private long totalUsers;
    private long totalDonors;
    private long totalBloodRequests;
    private long pendingRequests;
    private long acceptedRequests;
    private long rejectedRequests;
    private long cancelledRequests;
}

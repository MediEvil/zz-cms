package com.chestnut.contentcore.perms;

public interface ApprovePriv {

    String ApproveView = "approve:define:view";

    String ApproveViewAdd = "approve:define:add";

    String ApproveViewFreeze = "approve:define:freeze";

    String ApproveViewDelete = "approve:define:delete";

    String ApproveViewEdit = "approve:define:edit";

    String WaitForApproveView = "approve:waitFromApprove:view";

    String WaitForApproveDoApprove = "approve:waitFromApprove:doApprove";

    String ApproveHistoryView = "approve:approveHistory:view";
}

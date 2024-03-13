package com.chestnut.contentcore.perms;

public interface ApprovePriv {

    String ApproveView = "approve:define:view";

    String ApproveViewAdd = "approve:define:add";

    String ApproveViewFreeze = "approve:define:freeze";

    String ApproveViewDelete = "approve:define:delete";

    String ApproveNodeView = "approve:node:view";

    String ApproveViewEdit = "approve:define:edit";

    String WaitForApproveView = "approve:waitFromApprove:view";

    String ApproveManagementView = "approve:management:view";

    String MyContentView = "approve:myContent:view";

    String MyApplicationView = "approve:myApplication:view";

    String FinishView = "approve:finish:view";

    String ReturnView = "z ";

    String WaitForApproveDoApprove = "approve:waitFromApprove:doApprove";

}

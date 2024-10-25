package cc.flyflow.common.constants;

import jakarta.validation.groups.Default;

public interface ValidGroup extends Default {

    interface Crud extends ValidGroup{
        interface Create extends Crud{

        }



    }
    interface HandleTask extends ValidGroup{
        interface Reject extends Crud{
//拒绝任务
        }

    }
}

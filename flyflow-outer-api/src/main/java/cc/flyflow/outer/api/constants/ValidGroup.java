package cc.flyflow.outer.api.constants;

import jakarta.validation.groups.Default;

/**
 * @author xiaoge
 */
public interface ValidGroup extends Default {

    interface Crud extends ValidGroup {
        interface Create extends Crud {

        }

        interface Update extends Crud {

        }


    }

    interface HandleTask extends ValidGroup {
        interface Reject extends Crud {
//拒绝任务
        }

    }
}

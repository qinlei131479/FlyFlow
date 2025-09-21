package cc.flyflow.biz.convert;

import cc.flyflow.biz.entity.CorpCert;
import cc.flyflow.biz.vo.cert.response.QueryAllCorpCertVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhj
 * @version 1.0
 * @description: TODO
 * @date 2024/10/15 9:11
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING )
public interface CorpCertConvert {


    /**
     *  源类型 目标类型 成员变量相同类型 相同变量名 不用写{@link org.mapstruct.Mapping}来映射
     *
     * @param dept the dept
     * @return the dept dto
     */
    QueryAllCorpCertVo toQueryAllCorpCertVo(CorpCert user);
    CorpCert toSelf(CorpCert user);

    default List<QueryAllCorpCertVo> toQueryAllCorpCertVoList(List<CorpCert> userList){
        List<QueryAllCorpCertVo> userDtoList=new ArrayList<>(userList.size());
        for (CorpCert user : userList) {
            userDtoList.add(toQueryAllCorpCertVo(user));
        }
        return userDtoList;
    }
}

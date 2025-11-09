package cc.flyflow.cert.convert;

import cc.flyflow.cert.dto.response.QueryAllCorpCertVo;
import cc.flyflow.cert.entity.CorpCert;
import cc.flyflow.outer.api.dto.form.NodeUser;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-09T22:35:04+0800",
    comments = "version: 1.6.2, compiler: javac, environment: Java 17.0.12 (Oracle Corporation)"
)
@Component
public class CorpCertConvertImpl implements CorpCertConvert {

    @Override
    public QueryAllCorpCertVo toQueryAllCorpCertVo(CorpCert user) {
        if ( user == null ) {
            return null;
        }

        QueryAllCorpCertVo queryAllCorpCertVo = new QueryAllCorpCertVo();

        queryAllCorpCertVo.setId( user.getId() );
        queryAllCorpCertVo.setSealType( user.getSealType() );
        queryAllCorpCertVo.setAdminId( user.getAdminId() );
        queryAllCorpCertVo.setCorpName( user.getCorpName() );
        List<NodeUser> list = user.getAdmin();
        if ( list != null ) {
            queryAllCorpCertVo.setAdmin( new ArrayList<NodeUser>( list ) );
        }
        queryAllCorpCertVo.setTopText( user.getTopText() );
        queryAllCorpCertVo.setMiddleText( user.getMiddleText() );
        queryAllCorpCertVo.setUrl( user.getUrl() );

        return queryAllCorpCertVo;
    }

    @Override
    public CorpCert toSelf(CorpCert user) {
        if ( user == null ) {
            return null;
        }

        CorpCert corpCert = new CorpCert();

        corpCert.setTenantId( user.getTenantId() );
        corpCert.setId( user.getId() );
        corpCert.setDelFlag( user.getDelFlag() );
        corpCert.setCreateTime( user.getCreateTime() );
        corpCert.setUpdateTime( user.getUpdateTime() );
        corpCert.setSealType( user.getSealType() );
        corpCert.setAdminId( user.getAdminId() );
        corpCert.setCorpName( user.getCorpName() );
        List<NodeUser> list = user.getAdmin();
        if ( list != null ) {
            corpCert.setAdmin( new ArrayList<NodeUser>( list ) );
        }
        corpCert.setTopText( user.getTopText() );
        corpCert.setType( user.getType() );
        corpCert.setMiddleText( user.getMiddleText() );
        corpCert.setCertSubject( user.getCertSubject() );
        corpCert.setCertPassword( user.getCertPassword() );
        corpCert.setUniqueCode( user.getUniqueCode() );
        corpCert.setCertSn( user.getCertSn() );
        corpCert.setPfx( user.getPfx() );
        corpCert.setEffectStartTime( user.getEffectStartTime() );
        corpCert.setEffectEndTime( user.getEffectEndTime() );
        corpCert.setUrl( user.getUrl() );

        return corpCert;
    }
}

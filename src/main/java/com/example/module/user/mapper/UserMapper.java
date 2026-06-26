package com.example.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 修士名录 Mapper —— 仙籍玉册。
 * <p>
 * 继承 {@link BaseMapper} 后自动获得 CRUD、分页、条件构造器等能力，
 * 无需编写 XML 即可完成常见数据库操作。
 * </p>
 *
 * @author 修仙社团 · 名册殿
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    // BaseMapper 已提供：
    //   insert(T entity)
    //   deleteById(Serializable id)
    //   updateById(T entity)
    //   selectById(Serializable id)
    //   selectList(Wrapper<T> queryWrapper)
    //   selectPage(IPage<T> page, Wrapper<T> queryWrapper)
    //
    // 复杂查询可在此追加自定义方法 + XML
    @Update("UPDATE user SET spirit_stone = spirit_stone + #{amount} WHERE id = #{userId}")
    int addSpiritStone(@Param("userId") Long userId, @Param("amount") Integer amount);

    @Update("UPDATE user SET fortune = fortune + #{amount} WHERE id = #{userId}")
    int addFortune(@Param("userId") Long userId, @Param("amount") Integer amount);
}

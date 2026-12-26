package com.bilike.admin.mapper;

import com.bilike.admin.vo.AdminCommentVO;
import com.bilike.admin.vo.AdminDictionaryVO;
import com.bilike.admin.vo.AdminUserVO;
import com.bilike.admin.vo.AdminVideoVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 管理端业务数据访问接口。
 */
@Mapper
public interface AdminManageMapper {

    /**
     * 分页查询视频列表。
     *
     * @param statusId 视频状态，null 表示全部
     * @param keyword 标题关键字，null 表示全部
     * @param pageSize 每页条数
     * @param offset 偏移量
     * @return 视频列表
     */
    @Select("""
            <script>
            SELECT v.id, v.title, v.cover_image, v.status_id, v.view_count,
                   v.likes, v.coins, v.collections, v.shares,
                   COALESCE(u.nick_name, '') AS user_nick_name,
                   COALESCE(s.name, '') AS section_name,
                   COALESCE(t.name, '') AS type_name,
                   TO_CHAR(v.create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM video v
            LEFT JOIN auth_user u ON u.id = v.user_id
            LEFT JOIN video_section s ON s.id = v.section_id
            LEFT JOIN video_type t ON t.id = v.type
            <where>
              <if test="statusId != null">AND v.status_id = #{statusId}</if>
              <if test="keyword != null">AND v.title ILIKE '%' || #{keyword} || '%'</if>
            </where>
            ORDER BY v.id DESC
            LIMIT #{pageSize} OFFSET #{offset}
            </script>
            """)
    List<AdminVideoVO> selectVideos(@Param("statusId") Integer statusId,
                                    @Param("keyword") String keyword,
                                    @Param("pageSize") int pageSize,
                                    @Param("offset") int offset);

    /**
     * 统计符合筛选条件的视频总数。
     *
     * @param statusId 视频状态，null 表示全部
     * @param keyword 标题关键字，null 表示全部
     * @return 总数
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM video v
            <where>
              <if test="statusId != null">AND v.status_id = #{statusId}</if>
              <if test="keyword != null">AND v.title ILIKE '%' || #{keyword} || '%'</if>
            </where>
            </script>
            """)
    long countVideos(@Param("statusId") Integer statusId, @Param("keyword") String keyword);

    /**
     * 更新视频审核状态。
     *
     * @param id 视频主键
     * @param statusId 目标状态
     * @return 影响行数
     */
    @Update("UPDATE video SET status_id = #{statusId}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateVideoStatus(@Param("id") Integer id, @Param("statusId") Integer statusId);

    /**
     * 分页查询评论列表。
     *
     * @param delFlag 删除标志，null 表示全部
     * @param videoId 视频主键，null 表示全部
     * @param keyword 内容关键字，null 表示全部
     * @param pageSize 每页条数
     * @param offset 偏移量
     * @return 评论列表
     */
    @Select("""
            <script>
            SELECT c.id, c.video_id, COALESCE(v.title, '') AS video_title,
                   c.user_id, COALESCE(u.nick_name, '') AS user_nick_name,
                   c.content, c.likes, c.del_flag,
                   TO_CHAR(c.create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM video_comment c
            LEFT JOIN video v ON v.id = c.video_id
            LEFT JOIN auth_user u ON u.id = c.user_id
            <where>
              <if test="delFlag != null">AND c.del_flag = #{delFlag}</if>
              <if test="videoId != null">AND c.video_id = #{videoId}</if>
              <if test="keyword != null">AND c.content ILIKE '%' || #{keyword} || '%'</if>
            </where>
            ORDER BY c.id DESC
            LIMIT #{pageSize} OFFSET #{offset}
            </script>
            """)
    List<AdminCommentVO> selectComments(@Param("delFlag") Integer delFlag,
                                        @Param("videoId") Integer videoId,
                                        @Param("keyword") String keyword,
                                        @Param("pageSize") int pageSize,
                                        @Param("offset") int offset);

    /**
     * 统计符合筛选条件的评论总数。
     *
     * @param delFlag 删除标志，null 表示全部
     * @param videoId 视频主键，null 表示全部
     * @param keyword 内容关键字，null 表示全部
     * @return 总数
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM video_comment c
            <where>
              <if test="delFlag != null">AND c.del_flag = #{delFlag}</if>
              <if test="videoId != null">AND c.video_id = #{videoId}</if>
              <if test="keyword != null">AND c.content ILIKE '%' || #{keyword} || '%'</if>
            </where>
            </script>
            """)
    long countComments(@Param("delFlag") Integer delFlag,
                       @Param("videoId") Integer videoId,
                       @Param("keyword") String keyword);

    /**
     * 更新评论删除标志。
     *
     * @param id 评论主键
     * @param delFlag 删除标志
     * @return 影响行数
     */
    @Update("UPDATE video_comment SET del_flag = #{delFlag}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateCommentFlag(@Param("id") Integer id, @Param("delFlag") Integer delFlag);

    /**
     * 分页查询用户列表。
     *
     * @param status 账号状态，null 表示全部
     * @param keyword 用户名或昵称关键字，null 表示全部
     * @param pageSize 每页条数
     * @param offset 偏移量
     * @return 用户列表
     */
    @Select("""
            <script>
            SELECT id, user_name, nick_name, status, email, phone_number, user_type,
                   TO_CHAR(create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM auth_user
            WHERE del_flag = 0
            <if test="status != null">AND status = #{status}</if>
            <if test="keyword != null">AND (user_name ILIKE '%' || #{keyword} || '%'
                   OR nick_name ILIKE '%' || #{keyword} || '%')</if>
            ORDER BY id ASC
            LIMIT #{pageSize} OFFSET #{offset}
            </script>
            """)
    List<AdminUserVO> selectUsers(@Param("status") String status,
                                  @Param("keyword") String keyword,
                                  @Param("pageSize") int pageSize,
                                  @Param("offset") int offset);

    /**
     * 统计符合筛选条件的用户总数。
     *
     * @param status 账号状态，null 表示全部
     * @param keyword 用户名或昵称关键字，null 表示全部
     * @return 总数
     */
    @Select("""
            <script>
            SELECT COUNT(*) FROM auth_user
            WHERE del_flag = 0
            <if test="status != null">AND status = #{status}</if>
            <if test="keyword != null">AND (user_name ILIKE '%' || #{keyword} || '%'
                   OR nick_name ILIKE '%' || #{keyword} || '%')</if>
            </script>
            """)
    long countUsers(@Param("status") String status, @Param("keyword") String keyword);

    /**
     * 按主键查询用户。
     *
     * @param id 用户主键
     * @return 用户
     */
    @Select("""
            SELECT id, user_name, nick_name, status, email, phone_number, user_type,
                   TO_CHAR(create_time, 'YYYY-MM-DD HH24:MI:SS') AS create_time
            FROM auth_user WHERE id = #{id} AND del_flag = 0
            """)
    AdminUserVO selectUserById(@Param("id") Long id);

    /**
     * 更新用户账号状态。
     *
     * @param id 用户主键
     * @param status 目标状态
     * @return 影响行数
     */
    @Update("UPDATE auth_user SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateUserStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新用户资料。
     *
     * @param id 用户主键
     * @param nickName 昵称
     * @param email 邮箱
     * @param phoneNumber 手机号
     * @return 影响行数
     */
    @Update("""
            UPDATE auth_user SET nick_name = #{nickName}, email = #{email},
                                 phone_number = #{phoneNumber}, update_time = CURRENT_TIMESTAMP
            WHERE id = #{id} AND del_flag = 0
            """)
    int updateUser(@Param("id") Long id, @Param("nickName") String nickName,
                   @Param("email") String email, @Param("phoneNumber") String phoneNumber);

    /**
     * 逻辑删除用户。
     *
     * @param id 用户主键
     * @return 影响行数
     */
    @Update("UPDATE auth_user SET del_flag = 1, status = '1', update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND del_flag = 0")
    int deleteUser(@Param("id") Long id);

    /**
     * 查询视频分区字典。
     *
     * @return 字典列表
     */
    @Select("SELECT id, name FROM video_section ORDER BY id")
    List<AdminDictionaryVO> selectSections();

    /**
     * 新增视频分区。
     *
     * @param name 分区名称
     * @return 影响行数
     */
    @Insert("INSERT INTO video_section (name, sort, create_time) VALUES (#{name}, 0, CURRENT_TIMESTAMP)")
    int insertSection(@Param("name") String name);

    /**
     * 重命名视频分区。
     *
     * @param id 分区主键
     * @param name 分区名称
     * @return 影响行数
     */
    @Update("UPDATE video_section SET name = #{name} WHERE id = #{id}")
    int updateSection(@Param("id") Integer id, @Param("name") String name);

    /**
     * 查询视频类型字典。
     *
     * @return 字典列表
     */
    @Select("SELECT id, name FROM video_type ORDER BY id")
    List<AdminDictionaryVO> selectTypes();

    /**
     * 新增视频类型。
     *
     * @param name 类型名称
     * @return 影响行数
     */
    @Insert("INSERT INTO video_type (name, create_time) VALUES (#{name}, CURRENT_TIMESTAMP)")
    int insertType(@Param("name") String name);

    /**
     * 重命名视频类型。
     *
     * @param id 类型主键
     * @param name 类型名称
     * @return 影响行数
     */
    @Update("UPDATE video_type SET name = #{name} WHERE id = #{id}")
    int updateType(@Param("id") Integer id, @Param("name") String name);

    /**
     * 查询视频标签字典。
     *
     * @return 字典列表
     */
    @Select("SELECT id, name FROM video_tag ORDER BY id")
    List<AdminDictionaryVO> selectTags();

    /**
     * 新增视频标签。
     *
     * @param name 标签名称
     * @return 影响行数
     */
    @Insert("INSERT INTO video_tag (name, create_time) VALUES (#{name}, CURRENT_TIMESTAMP)")
    int insertTag(@Param("name") String name);

    /**
     * 重命名视频标签。
     *
     * @param id 标签主键
     * @param name 标签名称
     * @return 影响行数
     */
    @Update("UPDATE video_tag SET name = #{name} WHERE id = #{id}")
    int updateTag(@Param("id") Integer id, @Param("name") String name);
}

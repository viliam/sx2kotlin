package sx2kotlin.words

class Type {

    //jednoduchy typ

    //generika
         //--- jednoduche
         //--- out/in type
         //--- StartProjection   List<*>
    //nullability

    //funkcia


//    sealed interface TypeRef {
//        val nullable: Boolean
//
//        data class Simple(
//            val name: String,
//            val args: List<TypeArg> = emptyList(),
//            override val nullable: Boolean = false
//        ) : TypeRef
//
//        data class Function(
//            val params: List<TypeRef>,
//            val returnType: TypeRef,
//            val receiver: TypeRef? = null,
//            override val nullable: Boolean = false
//        ) : TypeRef
//    }
//
//    sealed interface TypeArg {
//        data class Invariant(val type: TypeRef) : TypeArg
//        data class Out(val type: TypeRef) : TypeArg
//        data class In(val type: TypeRef) : TypeArg
//        data object Star : TypeArg
//    }


}